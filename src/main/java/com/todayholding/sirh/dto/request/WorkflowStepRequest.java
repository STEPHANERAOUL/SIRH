package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour une étape de workflow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStepRequest {
    @NotNull(message = "L'ordre de l'étape est requis")
    @Min(value = 0, message = "L'ordre de l'étape doit être positif ou nul")
    private int stepOrder;

    @NotBlank(message = "Le nom de l'étape est requis")
    @Size(max = 100, message = "Le nom de l'étape ne doit pas dépasser 100 caractères")
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "Le rôle requis est requis")
    @Size(max = 50, message = "Le rôle requis ne doit pas dépasser 50 caractères")
    private String roleRequired;

    @Size(max = 100, message = "La permission requise ne doit pas dépasser 100 caractères")
    private String permissionRequired;

    @NotBlank(message = "L'action requise est requise")
    @Size(max = 50, message = "L'action requise ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "L'action requise ne peut contenir que des lettres et underscores")
    private String actionRequired;

    private boolean isAutomatic = false;

    @Size(max = 500, message = "La condition automatique ne doit pas dépasser 500 caractères")
    private String automaticCondition;

    @Size(max = 500, message = "L'expression de condition ne doit pas dépasser 500 caractères")
    private String conditionExpression;

    private Long notificationTemplateId;

    @Min(value = 0, message = "L'étape suivante en cas d'approbation doit être positive ou nulle")
    private Integer nextStepOnApprove;

    @Min(value = 0, message = "L'étape suivante en cas de rejet doit être positive ou nulle")
    private Integer nextStepOnReject;

    private boolean isOptional = false;

    @Min(value = 0, message = "Le délai d'expiration doit être positif ou nul")
    private Integer timeoutHours;

    @Size(max = 50, message = "Le rôle d'escalade ne doit pas dépasser 50 caractères")
    private String escalationRole;
}
