package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les analytiques liées aux congés.
 * Contient des statistiques sur les congés (types, statuts, durées, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveAnalyticsResponse {
    // Statistiques générales
    private long totalLeaves;
    private long pendingLeaves;
    private long approvedLeaves;
    private long rejectedLeaves;
    private long cancelledLeaves;
    private long newLeavesThisMonth;
    private long newLeavesThisYear;

    // Statistiques par type de congé
    private Map<String, Long> leavesByType;
    private Map<String, Double> avgDurationByType;

    // Statistiques par statut
    private Map<String, Long> leavesByStatus;

    // Statistiques par département
    private Map<String, Long> leavesByDepartment;
    private Map<String, Double> avgDurationByDepartment;

    // Statistiques par employé
    private Map<String, Long> leavesByEmployee;
    private List<EmployeeLeaveSummaryResponse> topEmployeesByLeavesTaken;

    // Statistiques par mois
    private Map<String, Long> leavesByMonth;
    private Map<String, Double> avgDurationByMonth;

    // Statistiques par durée
    private Map<String, Long> leavesByDurationRange; // Ex: {"1-5 jours": 10, "6-10 jours": 5}

    // Congés en attente (pour affichage dans un tableau)
    private List<LeaveSummaryResponse> pendingLeavese;

    // Congés approuvés récemment
    private List<LeaveSummaryResponse> recentlyApprovedLeaves;

    // Congés rejetés récemment
    private List<LeaveSummaryResponse> recentlyRejectedLeaves;

    // Soldes de congés par type
    private Map<String, Double> avgLeaveBalanceByType;

    // Soldes de congés par département
    private Map<String, Double> avgLeaveBalanceByDepartment;

    // Soldes de congés par employé
    private Map<String, Double> avgLeaveBalanceByEmployee;

    // Congés par raison (si applicable)
    private Map<String, Long> leavesByReason;

    // Métadonnées
    private String period;
    private LocalDateTime generatedAt;

    /**
     * DTO pour le résumé des congés par employé.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeLeaveSummaryResponse {
        private Long employeeId;
        private String employeeMatricule;
        private String employeeName;
        private String departmentName;
        private long totalLeavesTaken;
        private double avgLeaveDuration;
        private Map<String, Long> leavesByType; // Ex: {"CONGÉ_ANNUEL": 10, "CONGÉ_MALADIE": 2}
        private double remainingLeaveBalance;
    }
}
