package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Modèle pour les politiques de congés.
 * Définit les règles pour chaque type de congé (acquisition, limites, etc.).
 */
@Entity
@Table(name = "leave_policies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeavePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique de la politique
     */
    @NotBlank(message = "Le nom de la politique est requis")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    private String calculationMethod;// Ex: "FIXED", "PER_YEAR", "PER_MONTH"
    private String type; // Ex: "CONGÉ_ANNUEL", "CONGÉ_MALADIE"
    /**
     * Description de la politique
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Type de congé concerné
     */
    @NotNull(message = "Le type de congé est requis")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveType leaveType;

    /**
     * Nombre de jours par défaut accordés
     */
    @NotNull(message = "Les jours par défaut sont requis")
    @Min(value = 0, message = "Les jours par défaut doivent être positifs ou nuls")
    @Column(nullable = false)
    @Builder.Default
    private int defaultDays = 0;

    /**
     * Nombre maximum de jours autorisés par an
     */
    @NotNull(message = "Les jours maximum sont requis")
    @Min(value = 1, message = "Les jours maximum doivent être au moins 1")
    @Column(nullable = false)
    @Builder.Default
    private int maxDays = 30;

    /**
     * Jours de service minimum requis pour bénéficier de cette politique
     */
    @Min(value = 0, message = "Les jours de service minimum doivent être positifs ou nuls")
    @Column(name = "min_service_days")
    @Builder.Default
    private int minServiceDays = 0;

    /**
     * Taux d'acquisition des jours (ex: 2.08 pour 2.08 jours/mois)
     */
    @NotNull(message = "Le taux d'acquisition est requis")
    @Positive(message = "Le taux d'acquisition doit être positif")
    @Column(nullable = false)
    @Builder.Default
    private double accrualRate = 0.0;

    /**
     * Fréquence d'acquisition (MENSUEL ou ANNUEL)
     */
    @NotBlank(message = "La fréquence d'acquisition est requise")
    @Pattern(regexp = "^(MENSUEL|ANNUEL)$", message = "La fréquence doit être MENSUEL ou ANNUEL")
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String accrualFrequency = "MENSUEL";

    /**
     * Autorise le report des jours non utilisés
     */
    @Column(name = "carry_over_allowed", nullable = false)
    @Builder.Default
    private boolean carryOverAllowed = true;

    /**
     * Nombre maximum de jours reportables
     */
    @Min(value = 0, message = "Le nombre maximum de jours reportables doit être positif ou nul")
    @Column(name = "max_carry_over")
    @Builder.Default
    private int maxCarryOver = 5;

    /**
     * Nécessite une approbation pour les demandes de congé
     */
    @Column(name = "requires_approval", nullable = false)
    @Builder.Default
    private boolean requiresApproval = true;

    /**
     * Nécessite une pièce jointe pour les demandes de congé
     */
    @Column(name = "requires_document", nullable = false)
    @Builder.Default
    private boolean requiresDocument = false;

    /**
     * Département concerné (null = tous les départements)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicable_to_department_id")
    private Department applicableToDepartment;

    /**
     * Poste concerné (null = tous les postes)
     */
    @Size(max = 100, message = "Le poste applicable ne doit pas dépasser 100 caractères")
    @Column(name = "applicable_to_position", length = 100)
    private String applicableToPosition;

    /**
     * Date de début de validité
     */
    @Column(name = "effective_from")
    @Builder.Default
    private LocalDate effectiveFrom = LocalDate.now();

    /**
     * Date de fin de validité (null = pas de date de fin)
     */
    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    /**
     * Statut de la politique (active/inactive)
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    /**
     * Date de création
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Utilisateur qui a créé la politique
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié la politique en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Soldes de congés associés à cette politique
     */
    @OneToMany(mappedBy = "leavePolicy", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<LeaveBalance> leaveBalances = new HashSet<>();

    private double initialBalance;

    /**
     * Vérifie si la politique est applicable à un employé donné
     */
    public boolean isApplicableToEmployee(Employee employee) {
        // Vérifier si la politique est active
        if (!this.isActive) {
            return false;
        }

        // Vérifier la date de validité
        LocalDate today = LocalDate.now();
        if (this.effectiveFrom != null && today.isBefore(this.effectiveFrom)) {
            return false;
        }
        if (this.effectiveTo != null && today.isAfter(this.effectiveTo)) {
            return false;
        }

        // Vérifier le département
        if (this.applicableToDepartment != null && employee.getDepartment() == null) {
            return false;
        }
        if (this.applicableToDepartment != null && employee.getDepartment() != null &&
                !employee.getDepartment().getId().equals(this.applicableToDepartment.getId())) {
            return false;
        }

        // Vérifier le poste
        if (this.applicableToPosition != null && !this.applicableToPosition.equals(employee.getPosition())) {
            return false;
        }

        // Vérifier les jours de service minimum
        if (employee.getHireDate() != null) {

            long daysOfService = ChronoUnit.DAYS.between(employee.getHireDate(), today);
            if (daysOfService < this.minServiceDays) {
                return false;
            }
        }

        return true;
    }

    /**
     * Calcule les jours acquis pour un employé à une date donnée
     */
    public double calculateAccruedDays(Employee employee, LocalDate date) {
        if (!this.isApplicableToEmployee(employee)) {
            return 0.0;
        }

        if ("ANNUEL".equals(this.accrualFrequency)) {
            // Pour les politiques annuelles, retourner les jours par défaut
            return this.defaultDays;
        } else if ("MENSUEL".equals(this.accrualFrequency)) {
            // Pour les politiques mensuelles, calculer en fonction du taux
            long monthsOfService = ChronoUnit.MONTHS.between(employee.getHireDate(), date);
            return monthsOfService * this.accrualRate;
        }

        return 0.0;
    }

    public String getType() { return this.type; }
    public String getCalculationMethod() { return this.calculationMethod; }
    public double getInitialBalance() { return this.initialBalance; }
    
}
