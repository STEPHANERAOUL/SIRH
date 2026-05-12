package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO pour les requêtes liées aux détails des taxes de paie.
 * Utilisé pour créer, mettre à jour ou manipuler les détails des taxes
 * associés à un bulletin de paie.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollTaxDetailRequest {

    /**
     * ID de la paie à laquelle ce détail de taxe est associé.
     * Requise pour les opérations de mise à jour ou de suppression.
     */
    @NotNull(message = "L'ID de la paie est requis")
    private Long payrollId;

    /**
     * ID de la taxe associée à ce détail.
     * Exemple: ID de la taxe "CNPS" ou "IRPP" dans la base de données.
     */
    @NotNull(message = "L'ID de la taxe est requis")
    private Long taxId;

    /**
     * Nom de la taxe.
     * Exemple: "CNPS", "IRPP", "Taxe de Formation Professionnelle".
     */
    @NotBlank(message = "Le nom de la taxe est requis")
    @Size(max = 100, message = "Le nom de la taxe ne doit pas dépasser 100 caractères")
    private String taxName;

    /**
     * Type de la taxe.
     * Exemples: "SOCIAL", "IMPOT", "AUTRE".
     */
    @NotBlank(message = "Le type de taxe est requis")
    @Size(max = 50, message = "Le type de taxe ne doit pas dépasser 50 caractères")
    private String taxType;

    /**
     * Catégorie de la taxe.
     * Exemples: "CNPS", "IRPP", "TAXE_FORMATION", "TAXE_APPRENTISSAGE".
     */
    @NotBlank(message = "La catégorie de taxe est requise")
    @Size(max = 50, message = "La catégorie de taxe ne doit pas dépasser 50 caractères")
    private String taxCategory;

    /**
     * Taux de la taxe.
     * - Pour les taxes en pourcentage: valeur entre 0 et 100 (ex: 10 pour 10%).
     * - Pour les taxes fixes: montant fixe (ex: 5000 pour 5000 FCFA).
     */
    @NotNull(message = "Le taux de la taxe est requis")
    @PositiveOrZero(message = "Le taux doit être positif ou nul")
    private Double rate;

    /**
     * Type de taux.
     * Exemples: "PERCENTAGE" (pourcentage du salaire), "FIXED" (montant fixe).
     */
    @NotBlank(message = "Le type de taux est requis")
    @Size(max = 20, message = "Le type de taux ne doit pas dépasser 20 caractères")
    private String rateType;

    /**
     * Montant calculé de la taxe pour cette paie.
     * Ce champ peut être omis lors de la création (le montant sera calculé automatiquement).
     */
    @NotNull(message = "Le montant de la taxe est requis")
    @PositiveOrZero(message = "Le montant doit être positif ou nul")
    private Double amount;

    /**
     * Type de contribution.
     * Exemples: "EMPLOYEE" (contribution de l'employé), "EMPLOYER" (contribution de l'employeur), "BOTH" (les deux).
     */
    @NotBlank(message = "Le type de contribution est requis")
    @Size(max = 20, message = "Le type de contribution ne doit pas dépasser 20 caractères")
    private String contributionType;

    /**
     * Date de création du détail de taxe.
     * Utilisé pour les opérations de mise à jour.
     */
    private LocalDateTime createdAt;

    /**
     * Utilisateur ayant créé le détail de taxe.
     * Utilisé pour les opérations de mise à jour.
     */
    @Size(max = 50, message = "Le nom de l'utilisateur ne doit pas dépasser 50 caractères")
    private String createdBy;

    /**
     * Date de mise à jour du détail de taxe.
     * Utilisé pour les opérations de mise à jour.
     */
    private LocalDateTime updatedAt;

    /**
     * Utilisateur ayant mis à jour le détail de taxe.
     * Utilisé pour les opérations de mise à jour.
     */
    @Size(max = 50, message = "Le nom de l'utilisateur ne doit pas dépasser 50 caractères")
    private String updatedBy;

    /**
     * Description supplémentaire du détail de taxe (optionnelle).
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    /**
     * Métadonnées supplémentaires (optionnelles).
     * Exemple: {"baseAmount": 500000, "exemptAmount": 100000}.
     */
    private java.util.Map<String, Object> metadata;
}
