package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Requête pour générer un rapport personnalisé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {
    @NotBlank(message = "Le type de rapport est requis")
    @Pattern(regexp = "^(EMPLOYEE_LIST|PAYROLL_SUMMARY|LEAVE_REPORT|TIME_TRACKING|CONTRACT_EXPIRY|DEPARTMENT_STATS)$",
            message = "Le type de rapport doit être EMPLOYEE_LIST, PAYROLL_SUMMARY, LEAVE_REPORT, TIME_TRACKING, CONTRACT_EXPIRY ou DEPARTMENT_STATS")
    private String reportType;

    @NotBlank(message = "Le format est requis")
    @Pattern(regexp = "^(PDF|EXCEL|CSV)$", message = "Le format doit être PDF, EXCEL ou CSV")
    private String format;

    private LocalDate startDate;
    private LocalDate endDate;

    private List<Long> departmentIds;
    private List<Long> employeeIds;

    private List<String> employeeStatuses;
    private List<String> contractTypes;
    private List<String> leaveTypes;
    private List<String> leaveStatuses;

    @Size(max = 50, message = "Le regroupement ne doit pas dépasser 50 caractères")
    private String groupBy;

    private boolean includeInactive = false;

    @Size(max = 255, message = "Le nom du rapport ne doit pas dépasser 255 caractères")
    private String customReportName;

    public String getReportName() {
        return null;
    }

    public Map<String, Object> getParameters() {
        return null;
    }
}