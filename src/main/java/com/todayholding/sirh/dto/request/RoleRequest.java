package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Requête pour créer ou modifier un rôle.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequest {
    @NotBlank(message = "Le nom du rôle est requis")
    @Size(max = 50, message = "Le nom du rôle ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "Le nom du rôle ne peut contenir que des lettres et underscores")
    private String name;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    private boolean isSystemRole = false;

    private Set<Long> permissionIds;
}