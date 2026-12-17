package com.grocery.inventory.dto;

import jakarta.validation.constraints.NotNull;

public record QuantityRequest(@NotNull(message = "delta is required") Double delta) {
}
