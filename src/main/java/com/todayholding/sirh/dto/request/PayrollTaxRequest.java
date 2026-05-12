package com.todayholding.sirh.dto.request;

import com.todayholding.sirh.model.PayrollTax;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer ou modifier une taxe de paie.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollTaxRequest {
    @NotBlank(message = "Le nom de la taxe est requis")
    @Size(max = 100, message = "Le nom de la taxe ne doit pas dépasser 100 caractères")
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "Le type de taxe est requis")
    @Pattern(regexp = "^(SOCIAL|PATRONAL|IMPOT|AUTRE)$",
            message = "Le type doit être SOCIAL, PATRONAL, IMPOT ou AUTRE")
    private String type;

    @NotNull(message = "Le taux ou le montant fixe est requis")
    @PositiveOrZero(message = "Le taux doit être positif ou nul")
    private double rate;

    private boolean isPercentage = true;

    @PositiveOrZero(message = "Le montant fixe doit être positif ou nul")
    private double fixedAmount;

    @PositiveOrZero(message = "Le montant minimum doit être positif ou nul")
    private double minAmount;

    @PositiveOrZero(message = "Le montant maximum doit être positif ou nul")
    private double maxAmount;

    @PositiveOrZero(message = "Le montant applicable à partir de doit être positif ou nul")
    private double applicableFrom;

    @PositiveOrZero(message = "Le montant applicable jusqu'à doit être positif ou nul")
    private double applicableTo;

    private boolean isActive = true;

    @NotBlank(message = "Le code pays est requis")
    @Size(min = 2, max = 2, message = "Le code pays doit contenir exactement 2 caractères")
    private String countryCode = "CM";

    private boolean isEmployerContribution = false;

    public PayrollTax getCategory() {
        return null;
    }

    public Object getContributionType() {
        return null;
    }
}