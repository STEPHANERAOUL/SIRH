package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Détails des calculs de taxes pour une paie.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollTaxDetailResponse {
    private Long id;
    private String taxName;
    private String taxType;
    private double baseAmount;
    private double amount;
    private double rate;
    private boolean isPercentage;
    private boolean isEmployerContribution;
    private String description;
}
