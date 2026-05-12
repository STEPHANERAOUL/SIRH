package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO pour les analytiques liées aux employés.
 * Contient des statistiques sur les employés (démographie, performance, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeAnalyticsResponse {
    // Statistiques générales
    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private long newHiresThisMonth;
    private long newHiresThisYear;
    private long terminationsThisMonth;
    private long terminationsThisYear;

    // Statistiques démographiques
    private Map<String, Long> employeesByGender;
    private Map<String, Long> employeesByMaritalStatus;
    private Map<String, Long> employeesByNationality;
    private Map<String, Long> employeesByAgeGroup; // Ex: {"20-30": 10, "30-40": 20}

    // Statistiques par statut
    private Map<String, Long> employeesByStatus;

    // Statistiques par ancienneté
    private Map<String, Long> employeesByTenure; // Ex: {"0-1 an": 5, "1-5 ans": 15}

    // Statistiques par poste
    private Map<String, Long> employeesByPosition;

    // Statistiques par service
    private Map<String, Long> employeesByService;

    // Statistiques par direction
    private Map<String, Long> employeesByDirection;

    // Statistiques par département
    private Map<String, Long> employeesByDepartment;

    // Ancienneté moyenne (en années)
    private double avgTenureYears;

    // Âge moyen (en années)
    private double avgAge;

    // Taux de rotation (turnover rate)
    private double turnoverRate;

    // Employés récents (pour affichage dans un tableau)
    private List<EmployeeSummaryResponse> recentEmployees;

    // Employés par date d'embauche (pour graphiques)
    private Map<String, Long> employeesByHireDate;

    // Employés par date de naissance (pour graphiques)
    private Map<String, Long> employeesByBirthDate;

    // Statistiques de performance (si applicable)
    private Map<String, Double> avgPerformanceByDepartment;

    // Statistiques de formation
    private long employeesInTraining;
    private Map<String, Long> employeesByTrainingStatus;

    // Métadonnées
    private String period; // Période couverte par les analytiques (ex: "2024-01 à 2024-12")
    private LocalDateTime generatedAt;
}
