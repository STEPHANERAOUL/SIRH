package com.todayholding.sirh.dto.request;

import com.todayholding.sirh.model.LeaveType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Requête pour créer ou modifier une politique de congés.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeavePolicyRequest {
    @NotBlank(message = "Le nom de la politique est requis")
    @Size(max = 100, message = "Le nom de la politique ne doit pas dépasser 100 caractères")
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "Le type de congé est requis")
    private LeaveType leaveType;

    @NotNull(message = "Les jours par défaut sont requis")
    @PositiveOrZero(message = "Les jours par défaut doivent être positifs ou nuls")
    private int defaultDays;

    @NotNull(message = "Les jours maximum sont requis")
    @Positive(message = "Les jours maximum doivent être positifs")
    private int maxDays;

    @Min(value = 0, message = "Les jours de service minimum doivent être positifs ou nuls")
    private int minServiceDays = 0;

    @NotNull(message = "Le taux d'acquisition est requis")
    @Positive(message = "Le taux d'acquisition doit être positif")
    private double accrualRate;

    @NotBlank(message = "La fréquence d'acquisition est requise")
    @Pattern(regexp = "^(MENSUEL|ANNUEL)$", message = "La fréquence doit être MENSUEL ou ANNUEL")
    private String accrualFrequency;

    private boolean carryOverAllowed = true;

    @Min(value = 0, message = "Le nombre maximum de jours reportables doit être positif ou nul")
    private int maxCarryOver = 5;

    private boolean requiresApproval = true;

    private boolean requiresDocument = false;

    private Long applicableToDepartmentId;

    @Size(max = 100, message = "Le poste applicable ne doit pas dépasser 100 caractères")
    private String applicableToPosition;

    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    private boolean isActive = true;
}