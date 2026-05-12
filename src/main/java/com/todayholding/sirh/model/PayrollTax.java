package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle pour les taxes appliquées aux bulletins de paie.
 * Permet de configurer les différentes retenues et contributions
 * (sociales, patronales, impôts, etc.) pour le calcul automatique des paies.
 */
@Entity
@Table(name = "payroll_taxes",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "country_code"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollTax {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique de la taxe (ex: "Cotisation CNPS", "Impôt sur le Revenu")
     */
    @NotBlank(message = "Le nom de la taxe est requis")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Description détaillée de la taxe
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Type de taxe :
     * - SOCIAL : Cotisations sociales salariales
     * - PATRONAL : Cotisations patronales
     * - IMPOT : Impôts sur le revenu
     * - AUTRE : Autres retenues
     */
    @NotBlank(message = "Le type de taxe est requis")
    @Size(max = 20, message = "Le type ne doit pas dépasser 20 caractères")
    @Column(nullable = false, length = 20)
    private String type;

    /**
     * Taux de la taxe (ex: 0.102 pour 10.2%)
     * Utilisé si isPercentage = true
     */
    @PositiveOrZero(message = "Le taux doit être positif ou nul")
    @Column(nullable = false)
    @Builder.Default
    private double rate = 0.0;

    /**
     * Indique si la taxe est calculée en pourcentage
     */
    @Column(name = "is_percentage", nullable = false)
    @Builder.Default
    private boolean isPercentage = true;

    /**
     * Montant fixe de la taxe (utilisé si isPercentage = false)
     */
    @PositiveOrZero(message = "Le montant fixe doit être positif ou nul")
    @Column(name = "fixed_amount")
    @Builder.Default
    private double fixedAmount = 0.0;

    /**
     * Montant minimum pour l'application de la taxe
     */
    @PositiveOrZero(message = "Le montant minimum doit être positif ou nul")
    @Column(name = "min_amount")
    @Builder.Default
    private double minAmount = 0.0;

    /**
     * Montant maximum pour l'application de la taxe
     */
    @PositiveOrZero(message = "Le montant maximum doit être positif ou nul")
    @Column(name = "max_amount")
    @Builder.Default
    private double maxAmount = 0.0;

    /**
     * Montant à partir duquel la taxe s'applique
     */
    @PositiveOrZero(message = "Le montant applicable à partir de doit être positif ou nul")
    @Column(name = "applicable_from")
    @Builder.Default
    private double applicableFrom = 0.0;

    /**
     * Montant jusqu'auquel la taxe s'applique
     */
    @PositiveOrZero(message = "Le montant applicable jusqu'à doit être positif ou nul")
    @Column(name = "applicable_to")
    @Builder.Default
    private double applicableTo = 0.0;

    /**
     * Statut de la taxe (active/inactive)
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    /**
     * Code du pays pour lequel cette taxe s'applique (ex: "CM" pour Cameroun)
     */
    @NotBlank(message = "Le code pays est requis")
    @Size(min = 2, max = 2, message = "Le code pays doit contenir exactement 2 caractères")
    @Column(name = "country_code", nullable = false, length = 2)
    @Builder.Default
    private String countryCode = "CM";

    /**
     * Indique si c'est une contribution patronale
     */
    @Column(name = "is_employer_contribution", nullable = false)
    @Builder.Default
    private boolean isEmployerContribution = false;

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
     * Utilisateur qui a créé la taxe
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié la taxe en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Détails des taxes appliquées aux paies
     */
    @OneToMany(mappedBy = "tax", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PayrollTaxDetail> payrollTaxDetails = new ArrayList<>();
    private String rateType;

    /**
     * Méthode pour calculer le montant de la taxe pour un salaire donné
     * @param salary Le salaire brut
     * @return Le montant de la taxe
     */
    public double calculateAmount(double salary) {
        if (!this.isActive) {
            return 0.0;
        }

        double baseAmount = salary;

        // Appliquer les limites si nécessaire
        if (this.applicableFrom > 0 && baseAmount < this.applicableFrom) {
            return 0.0;
        }
        if (this.applicableTo > 0 && baseAmount > this.applicableTo) {
            baseAmount = this.applicableTo;
        }

        // Appliquer le montant minimum
        if (this.minAmount > 0 && baseAmount < this.minAmount) {
            baseAmount = this.minAmount;
        }

        // Calculer le montant
        double amount;
        if (this.isPercentage) {
            amount = baseAmount * this.rate;
        } else {
            amount = this.fixedAmount;
        }

        // Appliquer le montant maximum
        if (this.maxAmount > 0 && amount > this.maxAmount) {
            amount = this.maxAmount;
        }

        return amount;
    }

    /**
     * Méthode pour vérifier si la taxe s'applique à un salaire donné
     * @param salary Le salaire brut
     * @return true si la taxe s'applique, false sinon
     */
    public boolean isApplicable(double salary) {
        if (!this.isActive) {
            return false;
        }

        if (this.applicableFrom > 0 && salary < this.applicableFrom) {
            return false;
        }

        if (this.applicableTo > 0 && salary > this.applicableTo) {
            return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return "PayrollTax{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", rate=" + rate +
                ", isPercentage=" + isPercentage +
                ", fixedAmount=" + fixedAmount +
                ", countryCode='" + countryCode + '\'' +
                ", isEmployerContribution=" + isEmployerContribution +
                ", isActive=" + isActive +
                '}';
    }

    /**
     * Enum pour les types de taxes standard
     */
    public enum TaxType {
        SOCIAL("Cotisation Sociale"),
        PATRONAL("Cotisation Patronale"),
        IMPOT("Impôt"),
        AUTRE("Autre");

        private final String displayName;

        TaxType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Enum pour les codes de pays standard
     */
    public enum CountryCode {
        CM("Cameroun"),
        FR("France"),
        BE("Belgique"),
        CA("Canada"),
        US("États-Unis"),
        GB("Royaume-Uni"),
        DE("Allemagne"),
        ES("Espagne"),
        IT("Italie"),
        CH("Suisse");

        private final String countryName;

        CountryCode(String countryName) {
            this.countryName = countryName;
        }

        public String getCountryName() {
            return countryName;
        }
    }

    public String getRateType() { return this.rateType; }
    public double getRate() { return this.rate; }
    public String getName() { return this.name; }
}
