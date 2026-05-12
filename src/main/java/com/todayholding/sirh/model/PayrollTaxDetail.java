package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Modèle pour les détails des calculs de taxes pour une paie.
 * Stocke le montant de chaque taxe appliquée à une paie spécifique.
 */
@Entity
@Table(name = "payroll_tax_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollTaxDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Paie à laquelle ce détail de taxe est associé
     */
    @NotNull(message = "La paie est requise")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_id", nullable = false)
    private Payroll payroll;

    /**
     * Taxe appliquée
     */
    @NotNull(message = "La taxe est requise")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_id", nullable = false)
    private PayrollTax tax;

    /**
     * Montant de base sur lequel la taxe est calculée
     */
    @NotNull(message = "Le montant de base est requis")
    @Min(value = 0, message = "Le montant de base doit être positif ou nul")
    @Column(nullable = false)
    private double baseAmount;

    /**
     * Montant de la taxe calculée
     */
    @NotNull(message = "Le montant de la taxe est requis")
    @Min(value = 0, message = "Le montant de la taxe doit être positif ou nul")
    @Column(nullable = false)
    private double amount;

    /**
     * Taux de la taxe (si applicable)
     */
    @NotNull(message = "Le taux est requis")
    @Min(value = 0, message = "Le taux doit être positif ou nul")
    @Column(nullable = false)
    private double rate;

    /**
     * Indique si la taxe est calculée en pourcentage
     */
    @Column(name = "is_percentage", nullable = false)
    @Builder.Default
    private boolean isPercentage = true;

    /**
     * Date de création
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Méthode pour calculer le montant de la taxe
     */
    public double calculateAmount() {
        if (this.isPercentage) {
            return this.baseAmount * this.rate;
        } else {
            return this.tax.getFixedAmount();
        }
    }

    /**
     * Méthode pour mettre à jour le montant
     */
    public void updateAmount() {
        this.amount = this.calculateAmount();
    }

    /**
     * Vérifie si la taxe est une cotisation patronale
     */
    public boolean isEmployerContribution() {
        return this.tax != null && this.tax.isEmployerContribution();
    }
}
