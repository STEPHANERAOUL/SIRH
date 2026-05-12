package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Modèle pour les paramètres système.
 * Permet de configurer dynamiquement l'application sans redémarrage.
 */
@Entity
@Table(name = "settings",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"key"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Settings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Clé unique du paramètre (ex: company.name, hr.default-contract-type)
     */
    @NotBlank(message = "La clé est requise")
    @Size(max = 100, message = "La clé ne doit pas dépasser 100 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "La clé ne peut contenir que des lettres, chiffres, points, underscores et tirets")
    @Column(nullable = false, unique = true, length = 100)
    private String key;

    /**
     * Valeur du paramètre
     */
    @NotBlank(message = "La valeur est requise")
    @Lob
    @Column(nullable = false)
    private String value;

    /**
     * Description du paramètre
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Catégorie du paramètre (SYSTEM, HR, PAYROLL, NOTIFICATIONS, SECURITY, etc.)
     */
    @NotBlank(message = "La catégorie est requise")
    @Size(max = 50, message = "La catégorie ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "La catégorie ne peut contenir que des lettres et underscores")
    @Column(nullable = false, length = 50)
    @Builder.Default
    private String category = "SYSTEM";

    /**
     * Indique si le paramètre peut être modifié via l'interface
     */
    @Column(name = "is_editable", nullable = false)
    @Builder.Default
    private boolean isEditable = true;

    /**
     * Type de données (STRING, NUMBER, BOOLEAN, JSON)
     */
    @NotBlank(message = "Le type de données est requis")
    @Pattern(regexp = "^(STRING|NUMBER|BOOLEAN|JSON)$", message = "Le type de données doit être STRING, NUMBER, BOOLEAN ou JSON")
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String dataType = "STRING";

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
     * Utilisateur qui a créé le paramètre
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié le paramètre en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Méthode pour obtenir la valeur sous forme de String
     */
    public String getStringValue() {
        return this.value;
    }

    /**
     * Méthode pour obtenir la valeur sous forme d'entier
     */
    public int getIntValue() {
        try {
            return Integer.parseInt(this.value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Méthode pour obtenir la valeur sous forme de double
     */
    public double getDoubleValue() {
        try {
            return Double.parseDouble(this.value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Méthode pour obtenir la valeur sous forme de boolean
     */
    public boolean getBooleanValue() {
        return Boolean.parseBoolean(this.value);
    }

    /**
     * Méthode pour vérifier si la valeur est valide pour le type de données
     */
    public boolean isValidValue() {
        switch (this.dataType) {
            case "STRING":
                return true; // Toujours valide pour les chaînes
            case "NUMBER":
                try {
                    Double.parseDouble(this.value);
                    return true;
                } catch (NumberFormatException e) {
                    return false;
                }
            case "BOOLEAN":
                return this.value.equalsIgnoreCase("true") || this.value.equalsIgnoreCase("false");
            case "JSON":
                try {
                    // Vérification basique de la syntaxe JSON
                    if (this.value == null || this.value.isEmpty()) {
                        return false;
                    }
                    // Supprimer les espaces et vérifier les accolades
                    String trimmed = this.value.trim();
                    return (trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                            (trimmed.startsWith("[") && trimmed.endsWith("]"));
                } catch (Exception e) {
                    return false;
                }
            default:
                return true;
        }
    }

    /**
     * Méthode pour convertir la valeur en objet JSON (si applicable)
     */
    public Object getJsonValue() {
        if (!"JSON".equals(this.dataType)) {
            return this.value;
        }

        try {
            // Utiliser Jackson pour parser le JSON
            return com.fasterxml.jackson.databind.ObjectMapper.readValue(this.value, Object.class);
        } catch (Exception e) {
            return this.value;
        }
    }
}
