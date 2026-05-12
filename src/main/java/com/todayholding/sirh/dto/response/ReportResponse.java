package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Réponse pour un rapport généré.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportResponse {
    private String reportName;
    private String reportType; // EMPLOYEE_LIST, PAYROLL_SUMMARY, LEAVE_REPORT, etc.
    private String format; // PDF, EXCEL, CSV
    private byte[] data;
    private String fileName;
    private long recordCount;
    private LocalDateTime generatedAt;
    private String generatedBy;
    private String downloadUrl;
    private Map<String, Object> parameters; // Paramètres utilisés pour générer le rapport
}