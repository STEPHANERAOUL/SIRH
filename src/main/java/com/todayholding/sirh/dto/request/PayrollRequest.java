package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;

/**
 * Requête pour générer une paie pour un employé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRequest {
    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    @NotNull(message = "Le mois est requis")
    private YearMonth month;
}