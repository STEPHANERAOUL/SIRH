package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle pour les tickets de support.
 * Représente une demande d'assistance ou de support technique.
 */
@Entity
@Table(name = "support_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subject", nullable = false, length = 100)
    private String subject; // Sujet du ticket

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description; // Description détaillée du problème

    @Column(name = "priority", nullable = false, length = 20)
    @Builder.Default
    private String priority = "MEDIUM"; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(name = "category", nullable = false, length = 50)
    private String category; // Ex: TECHNICAL, HR, FINANCE, OTHER

    @Column(name = "type", nullable = false, length = 50)
    @Builder.Default
    private String type = "QUESTION"; // BUG, FEATURE_REQUEST, QUESTION, INCIDENT

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "OPEN"; // OPEN, IN_PROGRESS, RESOLVED, CLOSED

    @Column(name = "requester_id", nullable = false)
    private Long requesterId; // ID de l'utilisateur qui a créé le ticket

    @Column(name = "assigned_to_id")
    private Long assignedToId; // ID de l'utilisateur auquel le ticket est assigné

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt; // Date de création du ticket

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt; // Date de dernière mise à jour

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt; // Date de résolution

    @Column(name = "closed_at")
    private LocalDateTime closedAt; // Date de fermeture

    @Column(name = "created_by", length = 50)
    private String createdBy; // Utilisateur ayant créé le ticket

    @Column(name = "updated_by", length = 50)
    private String updatedBy; // Utilisateur ayant mis à jour le ticket

    @Column(name = "resolved_by", length = 50)
    private String resolvedBy; // Utilisateur ayant résolu le ticket

    @Column(name = "closed_by", length = 50)
    private String closedBy; // Utilisateur ayant fermé le ticket

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "support_ticket_tags", joinColumns = @JoinColumn(name = "ticket_id"))
    @Column(name = "tag")
    @Builder.Default
    private List<String> tags = new ArrayList<>(); // Tags pour catégoriser le ticket

    // ====================== Relations ======================

    /**
     * Relation avec le demandeur (User).
     * Utilise @MapsId pour éviter la duplication de la clé étrangère.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", insertable = false, updatable = false)
    private User requester;

    /**
     * Relation avec l'utilisateur assigné (User).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id", insertable = false, updatable = false)
    private User assignedTo;

    /**
     * Relation avec les commentaires du ticket.
     * CascadeType.ALL : les commentaires sont supprimés si le ticket est supprimé.
     */
    @OneToMany(
            mappedBy = "ticket",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SupportTicketComment> comments = new ArrayList<>();

    /**
     * Relation avec les pièces jointes du ticket.
     * CascadeType.ALL : les pièces jointes sont supprimées si le ticket est supprimé.
     */
    @OneToMany(
            mappedBy = "ticket",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SupportTicketAttachment> attachments = new ArrayList<>();

    // ====================== Méthodes Utilitaires ======================

    /**
     * Ajoute un commentaire au ticket.
     */
    public void addComment(SupportTicketComment comment) {
        comments.add(comment);
        comment.setTicket(this);
    }

    /**
     * Supprime un commentaire du ticket.
     */
    public void removeComment(SupportTicketComment comment) {
        comments.remove(comment);
        comment.setTicket(null);
    }

    /**
     * Ajoute une pièce jointe au ticket.
     */
    public void addAttachment(SupportTicketAttachment attachment) {
        attachments.add(attachment);
        attachment.setTicket(this);
    }

    /**
     * Supprime une pièce jointe du ticket.
     */
    public void removeAttachment(SupportTicketAttachment attachment) {
        attachments.remove(attachment);
        attachment.setTicket(null);
    }

    /**
     * Vérifie si le ticket est assigné à un utilisateur.
     */
    public boolean isAssigned() {
        return assignedToId != null;
    }

    /**
     * Vérifie si le ticket est résolu.
     */
    public boolean isResolved() {
        return "RESOLVED".equals(status);
    }

    /**
     * Vérifie si le ticket est fermé.
     */
    public boolean isClosed() {
        return "CLOSED".equals(status);
    }

    /**
     * Vérifie si le ticket est en attente.
     */
    public boolean isOpen() {
        return "OPEN".equals(status);
    }

    /**
     * Vérifie si le ticket est en cours de traitement.
     */
    public boolean isInProgress() {
        return "IN_PROGRESS".equals(status);
    }
}