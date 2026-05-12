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
 * DTO pour les analytiques liées aux pointages.
 * Contient des statistiques sur les heures travaillées, les retards, etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeAnalyticsResponse {
    // Statistiques générales
    private long totalTimeEntries;
    private long totalHoursWorked;
    private long totalMinutesWorked;
    private double avgHoursWorkedPerDay;
    private double avgHoursWorkedPerEmployee;

    // Statistiques par employé
    private Map<String, Long> hoursWorkedByEmployee;
    private Map<String, Long> timeEntriesByEmployee;
    private List<EmployeeTimeSummaryResponse> topEmployeesByHoursWorked;
    private List<EmployeeTimeSummaryResponse> topEmployeesByOvertime;

    // Statistiques par département
    private Map<String, Long> hoursWorkedByDepartment;
    private Map<String, Double> avgHoursWorkedByDepartment;
    private List<DepartmentTimeSummaryResponse> topDepartmentsByHoursWorked;

    // Statistiques par jour
    private Map<String, Long> hoursWorkedByDay; // Clé: "yyyy-MM-dd"
    private Map<String, Long> timeEntriesByDay;

    // Statistiques par type de pointage
    private Map<String, Long> timeEntriesByType;
    private Map<String, Long> hoursWorkedByType;

    // Statistiques des retards et départs anticipés
    private long totalLateArrivals;
    private long totalEarlyDepartures;
    private Map<String, Long> lateArrivalsByEmployee;
    private Map<String, Long> earlyDeparturesByEmployee;
    private Map<String, Long> lateArrivalsByDepartment;
    private Map<String, Long> earlyDeparturesByDepartment;

    // Heures supplémentaires
    private long totalOvertimeHours;
    private Map<String, Long> overtimeHoursByEmployee;
    private Map<String, Long> overtimeHoursByDepartment;

    // Statistiques par période (heure de la journée)
    private Map<String, Long> timeEntriesByHourOfDay; // Ex: {"08:00": 10, "09:00": 15}

    // Pointages récents
    private List<TimeEntrySummaryResponse> recentTimeEntries;

    // Alertes (ex: employés avec trop d'heures supplémentaires)
    private List<TimeAlertResponse> timeAlerts;

    // Métadonnées
    private String period;
    private LocalDateTime generatedAt;

    /**
     * DTO pour le résumé des pointages par employé.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeTimeSummaryResponse {
        private Long employeeId;
        private String employeeMatricule;
        private String employeeName;
        private String departmentName;
        private long totalHoursWorked;
        private long totalTimeEntries;
        private long lateArrivals;
        private long earlyDepartures;
        private long overtimeHours;
        private double avgHoursWorkedPerDay;
    }

    /**
     * DTO pour le résumé des pointages par département.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentTimeSummaryResponse {
        private Long departmentId;
        private String departmentName;
        private long totalHoursWorked;
        private long totalTimeEntries;
        private long lateArrivals;
        private long earlyDepartures;
        private long overtimeHours;
        private double avgHoursWorkedPerEmployee;
    }

    /**
     * DTO pour les alertes liées aux pointages.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimeAlertResponse {
        private String alertType; // Ex: "EXCESSIVE_OVERTIME", "FREQUENT_LATE_ARRIVALS"
        private String alertMessage;
        private Long employeeId;
        private String employeeName;
        private String departmentName;
        private int severity; // 1 (faible) à 5 (critique)
        private LocalDateTime alertDate;
        private Map<String, Object> details; // Détails spécifiques à l'alerte
    }
}
