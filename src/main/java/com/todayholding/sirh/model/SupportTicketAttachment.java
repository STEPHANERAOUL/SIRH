package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Modèle pour les pièces jointes des tickets de support.
 * Représente un fichier joint à un ticket ou à un commentaire de ticket.
 */
@Entity
@Table(name = "support_ticket_attachments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportTicketAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_id")
    private Long ticketId; // ID du ticket auquel la pièce jointe est associée (optionnel)

    @Column(name = "comment_id")
    private Long commentId; // ID du commentaire auquel la pièce jointe est associée (optionnel)

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName; // Nom original du fichier

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath; // Chemin vers le fichier stocké (ex: "/uploads/support/123/file.pdf")

    @Column(name = "file_size", nullable = false)
    private long fileSize; // Taille du fichier en octets

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType; // Type MIME du fichier (ex: "application/pdf", "image/png")

    @Column(name = "description", length = 500)
    private String description; // Description de la pièce jointe (optionnelle)

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt; // Date de création de la pièce jointe

    @Column(name = "created_by", nullable = false, length = 50)
    private String createdBy; // Utilisateur ayant ajouté la pièce jointe

    // ====================== Relations ======================

    /**
     * Relation avec le ticket de support.
     * Utilise @MapsId pour éviter la duplication de la clé étrangère.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", insertable = false, updatable = false)
    private SupportTicket ticket;

    /**
     * Relation avec le commentaire du ticket.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id", insertable = false, updatable = false)
    private SupportTicketComment comment;

    // ====================== Méthodes Utilitaires ======================

    /**
     * Vérifie si la pièce jointe est associée à un ticket.
     */
    public boolean isAttachedToTicket() {
        return ticketId != null;
    }

    /**
     * Vérifie si la pièce jointe est associée à un commentaire.
     */
    public boolean isAttachedToComment() {
        return commentId != null;
    }

    /**
     * Récupère l'URL du fichier (pour affichage dans le frontend).
     */
    public String getFileUrl() {
        // En production, utiliser un service de stockage (ex: AWS S3, Firebase Storage)
        // ou un contrôleur dédié pour servir les fichiers.
        return "/api/support/attachments/" + id + "/download";
    }
}
