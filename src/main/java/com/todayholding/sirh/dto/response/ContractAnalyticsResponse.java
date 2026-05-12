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
 * DTO pour les analytiques liées aux contrats.
 * Contient des statistiques sur les contrats (types, statuts, expirations, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractAnalyticsResponse {
    // Statistiques générales
    private long totalContracts;
    private long activeContracts;
    private long expiredContracts;
    private long terminatingSoonContracts; // Contrats expirant dans les 30 jours
    private long newContractsThisMonth;
    private long newContractsThisYear;

    // Statistiques par type de contrat
    private Map<String, Long> contractsByType;

    // Statistiques par statut
    private Map<String, Long> contractsByStatus;

    // Statistiques par département
    private Map<String, Long> contractsByDepartment;

    // Statistiques par poste
    private Map<String, Long> contractsByPosition;

    // Statistiques par durée
    private Map<String, Long> contractsByDuration; // Ex: {"0-1 an": 10, "1-5 ans": 20}

    // Statistiques par salaire
    private Map<String, Long> contractsBySalaryRange; // Ex: {"0-500K": 5, "500K-1M": 10}

    // Contrats expirant bientôt (dans les 30 jours)
    private List<ContractExpiryAlertResponse> expiringSoonContracts;

    // Contrats expirés
    private List<ContractExpiryAlertResponse> expiredContractt;

    // Contrats par date d'expiration (pour graphiques)
    private Map<String, Long> contractsByExpiryDate;

    // Contrats par date de début (pour graphiques)
    private Map<String, Long> contractsByStartDate;

    // Salaire moyen par type de contrat
    private Map<String, Double> avgSalaryByContractType;

    // Salaire moyen par département
    private Map<String, Double> avgSalaryByDepartment;

    // Coût total des salaires par type de contrat
    private Map<String, Double> totalSalaryCostByContractType;

    // Coût total des salaires par département
    private Map<String, Double> totalSalaryCostByDepartment;

    // Métadonnées
    private String period;
    private LocalDateTime generatedAt;

    /**
     * DTO pour les alertes d'expiration de contrat.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ContractExpiryAlertResponse {
        private Long contractId;
        private Long employeeId;
        private String employeeMatricule;
        private String employeeName;
        private String contractType;
        private LocalDate expiryDate;
        private int daysUntilExpiry;
        private String departmentName;
        private String position;
        private double salary;
    }
}