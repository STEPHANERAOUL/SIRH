package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DTO pour le résumé des informations d'un département.
 * Utilisé pour afficher les informations clés d'un département dans les tableaux de bord,
 * les listes déroulantes, ou les rapports.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentSummaryResponse {

    // ====================== Identifiants et Informations de Base ======================
    private Long id;
    private String code; // Code unique du département (ex: "HR", "FIN", "IT")
    private String name; // Nom du département (ex: "Ressources Humaines")
    private String description; // Description du département

    // ====================== Hiérarchie ======================
    private Long parentId; // ID du département parent (null si département racine)
    private String parentName; // Nom du département parent
    private List<DepartmentSummaryResponse> subDepartments; // Sous-départements (pour les arborescences)

    // ====================== Responsables ======================
    private Long managerId; // ID du responsable du département
    private String managerName; // Nom complet du responsable
    private String managerEmail; // Email du responsable
    private String managerMatricule; // Matricule du responsable

    // ====================== Statistiques des Employés ======================
    private long employeeCount; // Nombre total d'employés dans le département
    private long activeEmployeeCount; // Nombre d'employés actifs
    private long inactiveEmployeeCount; // Nombre d'employés inactifs
    private long newHiresThisMonth; // Nouveaux embauchés ce mois
    private long newHiresThisYear; // Nouveaux embauchés cette année
    private long terminationsThisMonth; // Départs ce mois
    private long terminationsThisYear; // Départs cette année

    // ====================== Statistiques des Postes ======================
    private Map<String, Long> employeesByPosition; // Employés par poste (ex: {"Manager": 2, "Développeur": 5})
    private String mostCommonPosition; // Poste le plus fréquent
    private long mostCommonPositionCount; // Nombre d'employés dans ce poste

    // ====================== Statistiques des Contrats ======================
    private long activeContractsCount; // Nombre de contrats actifs
    private long expiringContractsCount; // Nombre de contrats expirant bientôt (dans 30 jours)
    private long expiredContractsCount; // Nombre de contrats expirés
    private Map<String, Long> contractsByType; // Contrats par type (ex: {"CDI": 10, "CDD": 5})
    private double avgSalary; // Salaire moyen dans le département
    private double totalSalaryCost; // Coût total des salaires (somme des salaires bruts)
    private Map<String, Double> avgSalaryByPosition; // Salaire moyen par poste

    // ====================== Statistiques des Congés ======================
    private long pendingLeavesCount; // Nombre de congés en attente
    private long approvedLeavesCount; // Nombre de congés approuvés
    private long rejectedLeavesCount; // Nombre de congés rejetés
    private double avgLeaveDuration; // Durée moyenne des congés (en jours)
    private Map<String, Long> leavesByType; // Congés par type (ex: {"CONGÉ_ANNUEL": 10, "CONGÉ_MALADIE": 2})
    private Map<String, Long> leavesByStatus; // Congés par statut (ex: {"EN_ATTENTE": 5, "APPROUVÉ": 10})

    // ====================== Statistiques des Pointages ======================
    private long totalHoursWorked; // Heures totales travaillées (ce mois)
    private long totalTimeEntries; // Nombre total de pointages (ce mois)
    private double avgHoursWorkedPerDay; // Moyenne d'heures travaillées par jour
    private double avgHoursWorkedPerEmployee; // Moyenne d'heures travaillées par employé
    private long lateArrivalCount; // Nombre de retards (ce mois)
    private long earlyDepartureCount; // Nombre de départs anticipés (ce mois)
    private long overtimeHours; // Heures supplémentaires (ce mois)

    // ====================== Statistiques de la Paie ======================
    private double totalPayrollAmount; // Montant total de la paie (ce mois)
    private double avgPayrollAmount; // Montant moyen de la paie par employé
    private double totalTaxes; // Montant total des taxes (ce mois)
    private double totalSocialContributions; // Montant total des cotisations sociales (ce mois)

    // ====================== Statistiques des Performances ======================
    private double productivityScore; // Score de productivité (0-100)
    private double absenteeismRate; // Taux d'absentéisme (en %)
    private double turnoverRate; // Taux de rotation (en %)

    // ====================== Alertes ======================
    private List<DepartmentAlertResponse> alerts; // Alertes liées au département (ex: effectif insuffisant)

    // ====================== Métadonnées ======================
    private LocalDate createdAt; // Date de création du département
    private String createdBy; // Créé par
    private LocalDate updatedAt; // Date de mise à jour
    private String updatedBy; // Mis à jour par
    private boolean isActive; // Statut du département

    // ====================== DTOs Imbriqués ======================

    /**
     * DTO pour les alertes liées à un département.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentAlertResponse {
        private String alertType; // Type d'alerte (ex: "LOW_STAFF", "HIGH_TURNOVER", "EXPIRING_CONTRACTS")
        private String alertMessage; // Message de l'alerte
        private int severity; // Niveau de sévérité (1: faible, 5: critique)
        private LocalDate alertDate; // Date de l'alerte
        private Map<String, Object> details; // Détails supplémentaires (ex: {"requiredStaff": 10, "currentStaff": 5})
    }

    /**
     * DTO pour les sous-départements (simplifié pour éviter les références circulaires).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubDepartmentResponse {
        private Long id;
        private String code;
        private String name;
        private long employeeCount;
    }
}
