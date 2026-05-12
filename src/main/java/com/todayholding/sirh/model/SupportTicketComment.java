package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle pour les commentaires des tickets de support.
 * Représente un commentaire ajouté à un ticket de support.
 */
@Entity
@Table(name = "support_ticket_comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportTicketComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id", nullable = false)
    private Long ticketId; // ID du ticket auquel le commentaire est associé

    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
    private String comment; // Contenu du commentaire

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt; // Date de création du commentaire

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt; // Date de dernière mise à jour

    @Column(name = "created_by", nullable = false, length = 50)
    private String createdBy; // Utilisateur ayant créé le commentaire

    @Column(name = "updated_by", length = 50)
    private String updatedBy; // Utilisateur ayant mis à jour le commentaire

    // ====================== Relations ======================

    /**
     * Relation avec le ticket de support.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", insertable = false, updatable = false)
    private SupportTicket ticket;

    /**
     * Relation avec les pièces jointes du commentaire.
     * CascadeType.ALL : les pièces jointes sont supprimées si le commentaire est supprimé.
     */
    @OneToMany(
            mappedBy = "comment",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<SupportTicketAttachment> attachments = new ArrayList<>();

    // ====================== Méthodes Utilitaires ======================

    /**
     * Ajoute une pièce jointe au commentaire.
     */
    public void addAttachment(SupportTicketAttachment attachment) {
        attachments.add(attachment);
        attachment.setComment(this);
    }

    /**
     * Supprime une pièce jointe du commentaire.
     */
    public void removeAttachment(SupportTicketAttachment attachment) {
        attachments.remove(attachment);
        attachment.setComment(null);
    }
}
