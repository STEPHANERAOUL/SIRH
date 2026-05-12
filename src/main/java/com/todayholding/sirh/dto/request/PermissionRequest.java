package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer ou modifier une permission.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionRequest {
    @NotBlank(message = "Le nom de la permission est requis")
    @Size(max = 100, message = "Le nom de la permission ne doit pas dépasser 100 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "Le nom de la permission ne peut contenir que des lettres et underscores")
    private String name;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    @NotBlank(message = "La catégorie est requise")
    @Size(max = 50, message = "La catégorie ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "La catégorie ne peut contenir que des lettres et underscores")
    private String category;

    @NotBlank(message = "La ressource est requise")
    @Size(max = 100, message = "La ressource ne doit pas dépasser 100 caractères")
    private String resource;

    @NotBlank(message = "L'action est requise")
    @Size(max = 50, message = "L'action ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "L'action ne peut contenir que des lettres et underscores")
    private String action;
}
