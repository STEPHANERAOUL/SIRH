package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Modèle pour les templates de notifications.
 * Permet de personnaliser les messages envoyés par email, SMS ou in-app.
 */
@Entity
@Table(name = "notification_templates",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "channel"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique du template
     */
    @NotBlank(message = "Le nom du template est requis")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Type d'événement associé (ex: LEAVE_APPROVAL, CONTRACT_EXPIRY)
     */
    @NotBlank(message = "Le type d'événement est requis")
    @Size(max = 50, message = "Le type d'événement ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    private String eventType;

    /**
     * Canal de notification (EMAIL, SMS, IN_APP)
     */
    @NotBlank(message = "Le canal est requis")
    @Pattern(regexp = "^(EMAIL|SMS|IN_APP)$", message = "Le canal doit être EMAIL, SMS ou IN_APP")
    @Column(nullable = false, length = 20)
    private String channel;

    /**
     * Sujet du message (pour les emails)
     */
    @NotBlank(message = "Le sujet est requis")
    @Size(max = 255, message = "Le sujet ne doit pas dépasser 255 caractères")
    @Column(nullable = false, length = 255)
    private String subject;

    /**
     * Contenu du template (avec placeholders comme {{variable}})
     */
    @NotBlank(message = "Le template est requis")
    @Lob
    @Column(nullable = false)
    private String template;

    /**
     * Description du template
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Statut du template (actif/inactif)
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    /**
     * Destinataires par défaut (rôles ou emails séparés par des virgules)
     */
    @Size(max = 255, message = "Les destinataires par défaut ne doivent pas dépasser 255 caractères")
    @Column(name = "default_recipients", length = 255)
    private String defaultRecipients;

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
     * Utilisateur qui a créé le template
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié le template en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Workflows associés à ce template
     */
    @OneToMany(mappedBy = "notificationTemplateId", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<WorkflowStep> workflowSteps = new HashSet<>();

    /**
     * Méthode pour remplacer les placeholders dans le template
     */
    public String processTemplate(java.util.Map<String, String> variables) {
        if (this.template == null || this.template.isEmpty()) {
            return "";
        }

        String result = this.template;
        for (java.util.Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }

    /**
     * Méthode pour remplacer les placeholders dans le sujet
     */
    public String processSubject(java.util.Map<String, String> variables) {
        if (this.subject == null || this.subject.isEmpty()) {
            return "";
        }

        String result = this.subject;
        for (java.util.Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }

    /**
     * Vérifie si le template contient un placeholder donné
     */
    public boolean containsPlaceholder(String placeholder) {
        return this.template != null && this.template.contains("{{" + placeholder + "}}");
    }

    /**
     * Retourne la liste des placeholders utilisés dans le template
     */
    public java.util.List<String> getPlaceholders() {
        java.util.List<String> placeholders = new java.util.ArrayList<>();
        if (this.template == null || this.template.isEmpty()) {
            return placeholders;
        }

        // Expression régulière pour trouver les placeholders {{...}}
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\{\\{([^}]+)\\}\\}");
        java.util.regex.Matcher matcher = pattern.matcher(this.template);

        while (matcher.find()) {
            placeholders.add(matcher.group(1));
        }

        return placeholders;
    }
}