package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour ajuster une paie (bonus, pénalité, correction).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollAdjustmentRequest {
    @NotNull(message = "L'ID de la paie est requis")
    private Long payrollId;

    @NotBlank(message = "Le type d'ajustement est requis")
    @Pattern(regexp = "^(BONUS|PENALTY|CORRECTION|OVERTIME|ALLOWANCE)$",
            message = "Le type d'ajustement doit être BONUS, PENALTY, CORRECTION, OVERTIME ou ALLOWANCE")
    private String adjustmentType;

    @NotNull(message = "Le montant est requis")
    private double amount;

    @NotBlank(message = "La raison est requise")
    @Size(max = 255, message = "La raison ne doit pas dépasser 255 caractères")
    private String reason;

    @Size(max = 500, message = "Les notes ne doivent pas dépasser 500 caractères")
    private String notes;
}