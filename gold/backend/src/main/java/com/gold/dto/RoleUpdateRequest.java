package com.gold.dto;

import com.gold.model.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull(message = "Choose a role: PLAYER or ADMIN.") Role role) { }
