package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Réponse pour le tableau de bord d'un manager.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManagerDashboardResponse {
    // Statistiques de l'équipe
    private int teamSize;
    private long activeTeamMembers;
    private long inactiveTeamMembers;

    // Statistiques des congés
    private int teamPendingLeaves;
    private int teamApprovedLeaves;
    private int teamRejectedLeaves;
    private List<LeaveSummaryResponse> teamPendingLeave;

    // Statistiques des pointages
    private long totalTeamHoursWorked;
    private long teamLateArrivalCount;
    private long teamEarlyDepartureCount;

    // Statistiques de paie
    private double totalTeamPayrollAmount;
    private double averageTeamSalary;

    // Employés de l'équipe
    private List<EmployeeSummaryResponse> teamEmployees;

    // Pointages de l'équipe
    private List<TimeEntrySummaryResponse> teamTimeEntries;

    // Graphiques
    private Map<String, Long> teamLeaveByTypeChart;
    private Map<String, Long> teamLeaveByStatusChart;
    private Map<String, Double> teamHoursByDayChart;

    // Alertes
    private List<String> alerts;
}