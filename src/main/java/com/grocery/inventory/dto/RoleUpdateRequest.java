package com.grocery.inventory.dto;

import com.grocery.inventory.model.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull(message = "Role is required") Role role) {
}
