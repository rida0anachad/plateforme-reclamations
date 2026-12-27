package com.secdesk.auth_service.dto;

import com.secdesk.auth_service.entity.Role;

import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Le rôle est obligatoire")
        Role role
) {
}