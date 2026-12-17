package com.grocery.inventory.dto;

import com.grocery.inventory.model.StockAction;
import com.grocery.inventory.model.StockLog;

import java.time.Instant;

public record LogResponse(
        Long id,
        String itemName,
        String userName,
        String changeAmount,
        StockAction action,
        Instant createdAt
) {
    public static LogResponse from(StockLog l) {
        return new LogResponse(l.getId(), l.getItemName(), l.getUserName(),
                l.getChangeAmount(), l.getAction(), l.getCreatedAt());
    }
}
