package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer ou modifier un paramètre système.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettingsRequest {
    @NotBlank(message = "La clé est requise")
    @Size(max = 100, message = "La clé ne doit pas dépasser 100 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "La clé ne peut contenir que des lettres, chiffres, points, underscores et tirets")
    private String key;

    @NotBlank(message = "La valeur est requise")
    private String value;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "La catégorie est requise")
    @Size(max = 50, message = "La catégorie ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "La catégorie ne peut contenir que des lettres et underscores")
    private String category;

    private boolean isEditable = true;

    @NotBlank(message = "Le type de données est requis")
    @Pattern(regexp = "^(STRING|NUMBER|BOOLEAN|JSON)$", message = "Le type de données doit être STRING, NUMBER, BOOLEAN ou JSON")
    private String dataType;
}
