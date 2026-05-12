package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Modèle pour les coordonnées bancaires des employés.
 * Permet de stocker les informations nécessaires pour les virements de salaire.
 */
@Table(name = "bank_details",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"employee_id", "is_primary"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Employé propriétaire de ce compte bancaire
     */
    @NotNull(message = "L'employé est requis")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Nom de la banque
     */
    @NotBlank(message = "Le nom de la banque est requis")
    @Size(max = 100, message = "Le nom de la banque ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String bankName;

    /**
     * Nom de l'agence
     */
    @Size(max = 100, message = "Le nom de l'agence ne doit pas dépasser 100 caractères")
    @Column(name = "branch_name", length = 100)
    private String branchName;

    /**
     * Code de l'agence
     */
    @Size(max = 50, message = "Le code de l'agence ne doit pas dépasser 50 caractères")
    @Column(name = "branch_code", length = 50)
    private String branchCode;

    /**
     * Numéro de compte
     */
    @NotBlank(message = "Le numéro de compte est requis")
    @Size(max = 50, message = "Le numéro de compte ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    private String accountNumber;

    /**
     * IBAN (International Bank Account Number)
     */
    @Size(max = 50, message = "L'IBAN ne doit pas dépasser 50 caractères")
    @Column(length = 50)
    private String iban;

    /**
     * Code SWIFT/BIC
     */
    @Size(max = 50, message = "Le code SWIFT ne doit pas dépasser 50 caractères")
    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    /**
     * Nom du titulaire du compte
     */
    @NotBlank(message = "Le nom du titulaire du compte est requis")
    @Size(max = 100, message = "Le nom du titulaire ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String accountHolderName;

    /**
     * Type de compte (COURANT, EPARGNE, etc.)
     */
    @NotBlank(message = "Le type de compte est requis")
    @Size(max = 50, message = "Le type de compte ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    @Builder.Default
    private String accountType = "COURANT";

    /**
     * Devise du compte (XAF, EUR, USD, etc.)
     */
    @NotBlank(message = "La devise est requise")
    @Size(min = 3, max = 3, message = "La devise doit contenir exactement 3 caractères")
    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "XAF";

    /**
     * Indique si c'est le compte principal de l'employé
     */
    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean isPrimary = true;

    /**
     * Statut du compte (actif/inactif)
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
     * Utilisateur qui a créé le compte
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié le compte en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Vérifie si le compte est valide (tous les champs requis sont remplis)
     */
    public boolean isValid() {
        return this.bankName != null && !this.bankName.isEmpty() &&
                this.accountNumber != null && !this.accountNumber.isEmpty() &&
                this.accountHolderName != null && !this.accountHolderName.isEmpty() &&
                this.currency != null && !this.currency.isEmpty();
    }

    /**
     * Retourne une représentation formatée du compte bancaire
     */
    public String getFormattedAccount() {
        StringBuilder sb = new StringBuilder();
        sb.append("Banque: ").append(this.bankName);
        if (this.branchName != null && !this.branchName.isEmpty()) {
            sb.append(" (Agence: ").append(this.branchName).append(")");
        }
        sb.append("\nNuméro de compte: ").append(this.accountNumber);
        if (this.iban != null && !this.iban.isEmpty()) {
            sb.append("\nIBAN: ").append(this.iban);
        }
        if (this.swiftCode != null && !this.swiftCode.isEmpty()) {
            sb.append("\nSWIFT: ").append(this.swiftCode);
        }
        sb.append("\nTitulaire: ").append(this.accountHolderName);
        sb.append("\nType: ").append(this.accountType);
        sb.append("\nDevise: ").append(this.currency);
        return sb.toString();
    }
}
