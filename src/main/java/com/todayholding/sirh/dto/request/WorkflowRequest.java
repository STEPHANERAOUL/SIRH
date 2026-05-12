package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Requête pour créer ou modifier un workflow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowRequest {
    @NotBlank(message = "Le nom du workflow est requis")
    @Size(max = 100, message = "Le nom du workflow ne doit pas dépasser 100 caractères")
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "Le type d'entité est requis")
    @Size(max = 50, message = "Le type d'entité ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "Le type d'entité ne peut contenir que des lettres et underscores")
    private String entityType;

    private boolean isActive = true;

    private boolean isSystem = false;

    @Size(max = 50, message = "Le statut initial ne doit pas dépasser 50 caractères")
    private String initialStatus;

    @Size(max = 50, message = "Le statut final ne doit pas dépasser 50 caractères")
    private String finalStatus;

    private List<WorkflowStepRequest> steps;
}