package com.grocery.inventory.controller;

import com.grocery.inventory.dto.ItemRequest;
import com.grocery.inventory.dto.ItemResponse;
import com.grocery.inventory.dto.QuantityRequest;
import com.grocery.inventory.model.User;
import com.grocery.inventory.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /** GET /api/items?category=Dal&search=toor&lowStock=true  (all params optional) */
    @GetMapping
    public List<ItemResponse> list(@RequestParam(required = false) String category,
                                   @RequestParam(required = false) String search,
                                   @RequestParam(defaultValue = "false") boolean lowStock) {
        return itemService.list(category, search, lowStock);
    }

    /** ADMIN only (enforced in SecurityConfig) */
    @PostMapping
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest request,
                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(request, user));
    }

    /** ADMIN only */
    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable Long id,
                               @Valid @RequestBody ItemRequest request,
                               @AuthenticationPrincipal User user) {
        return itemService.update(id, request, user);
    }

    /** ADMIN and MEMBER. Body: { "delta": -0.5 } */
    @PatchMapping("/{id}/quantity")
    public ItemResponse adjustQuantity(@PathVariable Long id,
                                       @Valid @RequestBody QuantityRequest request,
                                       @AuthenticationPrincipal User user) {
        return itemService.adjustQuantity(id, request.delta(), user);
    }

    /** ADMIN only */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
