package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modèle pour les soldes de congés des employés.
 * Permet de suivre les jours acquis, utilisés et reportés.
 */
@Entity
@Table(name = "leave_balances",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"employee_id", "leave_type", "year"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Employé concerné par ce solde
     */
    @NotNull(message = "L'employé est requis")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Type de congé (CONGE_PAYE, RTT, MALADIE, etc.)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private String leaveType;

    /**
     * Solde actuel (balance = accrued + carriedOver - used)
     */
    @Column(nullable = false)
    @Min(value = 0, message = "Le solde ne peut pas être négatif")
    @Builder.Default
    private double balance = 0.0;

    /**
     * Jours acquis pour cette année
     */
    @Column(nullable = false)
    @Min(value = 0, message = "Les jours acquis ne peuvent pas être négatifs")
    @Builder.Default
    private double accrued = 0.0;

    /**
     * Jours utilisés pour cette année
     */
    @Column(nullable = false)
    @Min(value = 0, message = "Les jours utilisés ne peuvent pas être négatifs")
    @Builder.Default
    private double used = 0.0;

    /**
     * Jours reportés de l'année précédente
     */
    @Column(nullable = false)
    @Min(value = 0, message = "Les jours reportés ne peuvent pas être négatifs")
    @Builder.Default
    private double carriedOver = 0.0;

    /**
     * Année concernée par ce solde
     */
    @NotNull(message = "L'année est requise")
    @Column(nullable = false)
    private int year;

    /**
     * Date de dernière mise à jour du solde
     */
    @Column(name = "last_updated")
    @UpdateTimestamp
    private LocalDate lastUpdated;

    /**
     * Date de création du solde
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Utilisateur qui a créé/modifié le solde
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Politique de congés associée (optionnelle)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_policy_id")
    private LeavePolicy leavePolicy;
    private Long employeeId;
    private double initialBalance;

    /**
     * Méthode pour mettre à jour le solde après utilisation de jours
     */
    public void useDays(double days) {
        if (days > this.balance) {
            throw new IllegalArgumentException("Pas assez de jours disponibles. Solde: " + this.balance + ", Demandé: " + days);
        }
        this.used += days;
        this.balance = this.accrued + this.carriedOver - this.used;
    }

    /**
     * Méthode pour ajouter des jours acquis
     */
    public void addAccruedDays(double days) {
        this.accrued += days;
        this.balance += days;
    }

    /**
     * Méthode pour ajouter des jours reportés
     */
    public void addCarriedOverDays(double days) {
        this.carriedOver += days;
        this.balance += days;
    }

    /**
     * Méthode pour réinitialiser le solde pour une nouvelle année
     */
    public void resetForNewYear(double newAccruedDays, double maxCarryOver) {
        // Calculer les jours reportables (avec limite)
        double carryOverDays = Math.min(this.balance, maxCarryOver);
        this.carriedOver = carryOverDays;
        this.accrued = newAccruedDays;
        this.used = 0.0;
        this.balance = newAccruedDays + carryOverDays;
        this.year++;
    }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
    public void setYear(int year) { this.year = year; }
    public void setInitialBalance(double initialBalance) { this.initialBalance = initialBalance; }
    public void setUsed(double used) { this.used = used; }
    public void setBalance(double balance) { this.balance = balance; }

    /**
     * Vérifie si l'employé a suffisamment de jours pour une demande
     */
    public boolean hasEnoughDays(double requestedDays) {
        return this.balance >= requestedDays;
    }

    /**
     * Retourne le solde disponible (balance)
     */
    public double getAvailableDays() {
        return this.balance;
    }
}
