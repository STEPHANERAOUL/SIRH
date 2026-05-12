package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * Réponse détaillée pour un bulletin de paie.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollResponse {
    private Long id;
    private YearMonth month;
    private double grossSalary;
    private double netSalary;
    private double deductions;
    private double taxes;
    private LocalDate generatedAt;
    private String paymentMethod;
    private String bankTransferStatus;
    private LocalDateTime bankTransferDate;
    private String bankTransferReference;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private String employeePosition;
    private String employeeDepartment;
    private String employeeBankAccount;
    private String employeeBankName;
    private List<PayrollTaxDetailResponse> taxDetails;
    private byte[] pdfBulletin; // Pour téléchargement direct
    private String pdfBulletinUrl; // Pour accès via URL
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}