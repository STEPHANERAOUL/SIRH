package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les analytiques liées aux départements.
 * Contient des statistiques sur les départements (effectifs, performance, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentAnalyticsResponse {
    // Statistiques générales
    private long totalDepartments;
    private long activeDepartments;
    private long inactiveDepartments;

    // Statistiques par département
    private Map<String, DepartmentSummaryResponse> departmentStats;

    // Statistiques des effectifs par département
    private Map<String, Long> employeeCountByDepartment;
    private Map<String, Long> activeEmployeeCountByDepartment;
    private Map<String, Long> inactiveEmployeeCountByDepartment;

    // Statistiques des congés par département
    private Map<String, Long> pendingLeavesByDepartment;
    private Map<String, Long> approvedLeavesByDepartment;
    private Map<String, Long> rejectedLeavesByDepartment;
    private Map<String, Double> avgLeaveDurationByDepartment;

    // Statistiques des pointages par département
    private Map<String, Long> totalHoursWorkedByDepartment;
    private Map<String, Long> lateArrivalCountByDepartment;
    private Map<String, Long> earlyDepartureCountByDepartment;
    private Map<String, Double> avgHoursWorkedByDepartment;

    // Statistiques de paie par département
    private Map<String, Double> totalPayrollByDepartment;
    private Map<String, Double> avgSalaryByDepartment;
    private Map<String, Double> totalTaxesByDepartment;
    private Map<String, Double> totalSocialContributionsByDepartment;

    // Statistiques des contrats par département
    private Map<String, Long> activeContractsByDepartment;
    private Map<String, Long> expiringContractsByDepartment;
    private Map<String, Double> avgContractDurationByDepartment;

    // Top départements (par effectif, performance, etc.)
    private List<DepartmentSummaryResponse> topDepartmentsByEmployeeCount;
    private List<DepartmentSummaryResponse> topDepartmentsByPerformance;
    private List<DepartmentSummaryResponse> topDepartmentsByProductivity;

    // Départements avec des alertes (ex: effectif insuffisant, contrats expirant)
    private List<DepartmentAlertResponse> departmentAlerts;

    // Hiérarchie des départements (pour affichage sous forme d'arborescence)
    private List<DepartmentTreeResponse> departmentHierarchy;

    // Métadonnées
    private String period;
    private LocalDateTime generatedAt;

    /**
     * DTO pour les alertes liées à un département.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentAlertResponse {
        private String departmentId;
        private String departmentName;
        private String alertType; // Ex: "LOW_STAFF", "EXPIRING_CONTRACTS"
        private String alertMessage;
        private int severity; // 1 (faible) à 5 (critique)
        private LocalDateTime alertDate;
    }

    /**
     * DTO pour la hiérarchie des départements (arborescence).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentTreeResponse {
        private String id;
        private String name;
        private String parentId;
        private List<DepartmentTreeResponse> children;
        private long employeeCount;
        private double avgSalary;
    }
}
