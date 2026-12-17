package com.grocery.inventory.dto;

import com.grocery.inventory.model.Category;
import com.grocery.inventory.model.Unit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ItemRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @NotNull(message = "Category is required")
        Category category,

        @NotNull(message = "Quantity is required")
        @PositiveOrZero(message = "Quantity cannot be negative")
        Double quantity,

        @NotNull(message = "Unit is required")
        Unit unit,

        @NotNull(message = "Minimum threshold is required")
        @PositiveOrZero(message = "Minimum threshold cannot be negative")
        Double minThreshold
) {
}
