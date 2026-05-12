package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les analytiques liées à la paie.
 * Contient des statistiques sur les salaires, taxes, cotisations, etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollAnalyticsResponse {
    // Statistiques générales
    private long totalPayrolls;
    private double totalGrossSalary;
    private double totalNetSalary;
    private double totalTaxes;
    private double totalSocialContributions;
    private double avgGrossSalary;
    private double avgNetSalary;
    private double avgTaxRate;
    private double avgSocialContributionRate;

    // Statistiques par mois
    private Map<String, Double> grossSalaryByMonth; // Clé: "yyyy-MM"
    private Map<String, Double> netSalaryByMonth;
    private Map<String, Double> taxesByMonth;
    private Map<String, Double> socialContributionsByMonth;

    // Statistiques par département
    private Map<String, Double> grossSalaryByDepartment;
    private Map<String, Double> netSalaryByDepartment;
    private Map<String, Double> taxesByDepartment;
    private Map<String, Double> socialContributionsByDepartment;
    private Map<String, Double> avgSalaryByDepartment;

    // Statistiques par employé
    private Map<String, Double> grossSalaryByEmployee;
    private Map<String, Double> netSalaryByEmployee;
    private List<EmployeePayrollSummaryResponse> topEmployeesBySalary;

    // Statistiques par type de contrat
    private Map<String, Double> grossSalaryByContractType;
    private Map<String, Double> netSalaryByContractType;
    private Map<String, Long> payrollCountByContractType;

    // Statistiques par poste
    private Map<String, Double> grossSalaryByPosition;
    private Map<String, Double> netSalaryByPosition;

    // Répartition des coûts
    private Map<String, Double> costBreakdown; // Ex: {"SALAIRES": 500000, "TAXES": 100000, "COTISATIONS": 150000}

    // Historique des salaires (pour graphiques)
    private Map<String, Double> salaryHistory; // Clé: "yyyy-MM", Valeur: salaire moyen

    // Alertes (ex: salaires anormalement élevés)
    private List<PayrollAlertResponse> payrollAlerts;

    // Paies récentes
    private List<PayrollSummaryResponse> recentPayrolls;

    // Métadonnées
    private String period;
    private LocalDateTime generatedAt;

    /**
     * DTO pour le résumé de la paie par employé.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeePayrollSummaryResponse {
        private Long employeeId;
        private String employeeMatricule;
        private String employeeName;
        private String departmentName;
        private String position;
        private double grossSalary;
        private double netSalary;
        private double taxes;
        private double socialContributions;
        private String contractType;
        private YearMonth lastPayrollMonth;
    }

    /**
     * DTO pour les alertes liées à la paie.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PayrollAlertResponse {
        private String alertType; // Ex: "HIGH_SALARY", "TAX_ANOMALY"
        private String alertMessage;
        private Long employeeId;
        private String employeeName;
        private String departmentName;
        private int severity; // 1 (faible) à 5 (critique)
        private LocalDateTime alertDate;
        private Map<String, Object> details; // Détails spécifiques à l'alerte
    }
}
