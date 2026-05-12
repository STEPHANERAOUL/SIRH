package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Réponse pour une taxe de paie.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollTaxResponse {
    private Long id;
    private String name;
    private String description;
    private String type; // SOCIAL, PATRONAL, IMPOT, AUTRE
    private double rate;
    private boolean isPercentage;
    private double fixedAmount;
    private double minAmount;
    private double maxAmount;
    private double applicableFrom;
    private double applicableTo;
    private boolean isActive;
    private String countryCode;
    private boolean isEmployerContribution;
}
