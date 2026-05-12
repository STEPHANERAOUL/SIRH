package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Réponse complète pour un tableau de bord.
 * Contient toutes les statistiques et données nécessaires.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    // Statistiques générales
    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private long newHiresThisMonth;
    private long terminationsThisMonth;

    // Statistiques des contrats
    private long totalContracts;
    private long activeContracts;
    private long expiringContracts;
    private long newContractsThisMonth;

    // Statistiques des congés
    private long pendingLeaves;
    private long approvedLeaves;
    private long rejectedLeaves;
    private long leavesThisMonth;

    // Statistiques des pointages
    private long totalHoursWorked;
    private long totalTimeEntries;
    private long lateArrivalCount;
    private long earlyDepartureCount;

    // Statistiques de paie
    private long totalPayrolls;
    private double totalPayrollAmount;
    private double averageSalary;

    // Statistiques par département
    private List<DepartmentStatsResponse> departmentStats;

    // Données récentes
    private List<EmployeeSummaryResponse> recentEmployees;
    private List<ContractSummaryResponse> recentContracts;
    private List<LeaveSummaryResponse> recentLeaves;
    private List<TimeEntrySummaryResponse> recentTimeEntries;
    private List<PayrollSummaryResponse> recentPayrolls;

    // Informations spécifiques à l'employé
    private EmployeeSummaryResponse employeeSummary;
    private ContractSummaryResponse activeContract;
    private List<LeaveBalanceSummaryResponse> leaveBalances;
    private List<NotificationResponse> recentNotifications;

    // Graphiques
    private Map<String, Long> employeeByDepartmentChart;
    private Map<String, Long> employeeByPositionChart;
    private Map<String, Long> leaveByTypeChart;
    private Map<String, Long> leaveByStatusChart;
    private Map<String, Double> payrollByMonthChart;

    // Filtres appliqués
    private String filterPeriod;
    private List<Long> filterDepartmentIds;
    private List<String> filterStatuses;
}
