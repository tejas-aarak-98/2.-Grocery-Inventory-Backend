package com.grocery.inventory.dto;

import com.grocery.inventory.model.Category;
import com.grocery.inventory.model.GroceryItem;
import com.grocery.inventory.model.StockStatus;
import com.grocery.inventory.model.Unit;

import java.time.Instant;

public record ItemResponse(
        Long id,
        String name,
        Category category,
        double quantity,
        Unit unit,
        double minThreshold,
        StockStatus status,
        String updatedBy,
        Instant updatedAt
) {
    public static ItemResponse from(GroceryItem i) {
        return new ItemResponse(
                i.getId(),
                i.getName(),
                i.getCategory(),
                i.getQuantity(),
                i.getUnit(),
                i.getMinThreshold(),
                i.computeStatus(),
                i.getUpdatedByName(),
                i.getUpdatedAt()
        );
    }
}
