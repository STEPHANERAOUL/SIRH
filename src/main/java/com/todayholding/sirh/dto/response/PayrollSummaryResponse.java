package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Résumé d'un bulletin de paie pour les listes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollSummaryResponse {
    private Long id;
    private YearMonth month;
    private double grossSalary;
    private double netSalary;
    private double deductions;
    private double taxes;
    private LocalDate generatedAt;
    private String paymentMethod;
    private String bankTransferStatus;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
}