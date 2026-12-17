package com.grocery.inventory.service;

import com.grocery.inventory.dto.ItemRequest;
import com.grocery.inventory.dto.ItemResponse;
import com.grocery.inventory.exception.BadRequestException;
import com.grocery.inventory.exception.ConflictException;
import com.grocery.inventory.exception.ResourceNotFoundException;
import com.grocery.inventory.model.*;
import com.grocery.inventory.repository.GroceryItemRepository;
import com.grocery.inventory.repository.StockLogRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class ItemService {

    private static final double MAX_DELTA = 100_000;

    private final GroceryItemRepository itemRepository;
    private final StockLogRepository logRepository;

    public ItemService(GroceryItemRepository itemRepository, StockLogRepository logRepository) {
        this.itemRepository = itemRepository;
        this.logRepository = logRepository;
    }

    // ------------------------------------------------------------------ READ

    @Transactional(readOnly = true)
    public List<ItemResponse> list(String category, String search, boolean lowStockOnly) {
        Category cat = parseCategory(category);

        Specification<GroceryItem> spec = (root, query, cb) -> cb.conjunction();
        if (cat != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), cat));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + escapeLike(search.trim().toLowerCase(Locale.ROOT)) + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern, '\\'));
        }

        List<ItemResponse> items = itemRepository
                .findAll(spec, Sort.by(Sort.Order.asc("name").ignoreCase()))
                .stream()
                .map(ItemResponse::from)
                .toList();

        if (lowStockOnly) {
            // Shopping list: LOW_STOCK + OUT_OF_STOCK, most urgent (out of stock) first
            return items.stream()
                    .filter(i -> i.status() != StockStatus.IN_STOCK)
                    .sorted(Comparator.comparing(ItemResponse::status)
                            .thenComparing(i -> i.name().toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return items;
    }

    // ---------------------------------------------------------------- CREATE

    @Transactional
    public ItemResponse create(ItemRequest req, User actor) {
        String name = req.name().trim();
        if (itemRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("An item named '" + name + "' already exists");
        }

        GroceryItem item = new GroceryItem();
        applyFields(item, req, name);
        touch(item, actor);
        item = itemRepository.save(item);

        if (item.getQuantity() > 0) {
            writeLog(item, actor, item.getQuantity());
        }
        return ItemResponse.from(item);
    }

    // ---------------------------------------------------------------- UPDATE

    @Transactional
    public ItemResponse update(Long id, ItemRequest req, User actor) {
        GroceryItem item = itemRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        String name = req.name().trim();
        if (itemRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("An item named '" + name + "' already exists");
        }

        double oldQuantity = item.getQuantity();
        applyFields(item, req, name);
        touch(item, actor);
        item = itemRepository.save(item);

        // If an admin corrected the quantity from the edit form, record that too
        double delta = round(item.getQuantity() - oldQuantity);
        if (delta != 0) {
            writeLog(item, actor, delta);
        }
        return ItemResponse.from(item);
    }

    // -------------------------------------------------------- QUICK +/- UPDATE

    @Transactional
    public ItemResponse adjustQuantity(Long id, double delta, User actor) {
        if (!Double.isFinite(delta) || delta == 0) {
            throw new BadRequestException("delta must be a non-zero number");
        }
        if (Math.abs(delta) > MAX_DELTA) {
            throw new BadRequestException("delta is too large");
        }

        GroceryItem item = itemRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        double oldQuantity = item.getQuantity();
        double newQuantity = Math.max(0, round(oldQuantity + delta)); // never go below zero
        double actualChange = round(newQuantity - oldQuantity);

        if (actualChange == 0) {
            // e.g. pressing "-" on an item that is already at 0: nothing to change or log
            return ItemResponse.from(item);
        }

        item.setQuantity(newQuantity);
        touch(item, actor);
        item = itemRepository.save(item);
        writeLog(item, actor, actualChange);
        return ItemResponse.from(item);
    }

    // ---------------------------------------------------------------- DELETE

    @Transactional
    public void delete(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item not found");
        }
        itemRepository.deleteById(id); // activity logs are kept (they store the item name)
    }

    // --------------------------------------------------------------- HELPERS

    private void applyFields(GroceryItem item, ItemRequest req, String name) {
        item.setName(name);
        item.setCategory(req.category());
        item.setQuantity(round(req.quantity()));
        item.setUnit(req.unit());
        item.setMinThreshold(round(req.minThreshold()));
    }

    private void touch(GroceryItem item, User actor) {
        item.setUpdatedByUserId(actor.getId());
        item.setUpdatedByName(actor.getName());
        item.setUpdatedAt(Instant.now());
    }

    private void writeLog(GroceryItem item, User actor, double change) {
        StockLog log = new StockLog();
        log.setItemId(item.getId());
        log.setItemName(item.getName());
        log.setUserId(actor.getId());
        log.setUserName(actor.getName());
        log.setChangeAmount(formatChange(change, item.getUnit()));
        log.setAction(change < 0 ? StockAction.USED : StockAction.RESTOCKED);
        log.setCreatedAt(Instant.now());
        logRepository.save(log);
    }

    /** "-0.5 kg", "+2 pkt", "+100 g" */
    static String formatChange(double change, Unit unit) {
        String sign = change < 0 ? "-" : "+";
        String number = BigDecimal.valueOf(Math.abs(change)).stripTrailingZeros().toPlainString();
        return sign + number + " " + unit.getLabel();
    }

    /** Avoids floating point noise such as 0.30000000000000004. */
    private static double round(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }

    private static Category parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        try {
            return Category.fromLabel(category);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
