package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.SupportTicketAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des pièces jointes des tickets de support.
 * Permet de rechercher, filtrer et supprimer les pièces jointes par ticket, commentaire, etc.
 */
@Repository
public interface SupportTicketAttachmentRepository extends JpaRepository<SupportTicketAttachment, Long> {

    // ====================== Requêtes de Base ======================

    /**
     * Trouve une pièce jointe par son ID.
     */
    Optional<SupportTicketAttachment> findById(Long id);

    /**
     * Trouve toutes les pièces jointes.
     */
    List<SupportTicketAttachment> findAll();

    // ====================== Requêtes par Ticket ======================

    /**
     * Trouve les pièces jointes d'un ticket.
     */
    List<SupportTicketAttachment> findByTicketId(Long ticketId);

    /**
     * Trouve les pièces jointes d'un ticket et d'un commentaire spécifique.
     */
    List<SupportTicketAttachment> findByTicketIdAndCommentId(Long ticketId, Long commentId);

    /**
     * Compte les pièces jointes d'un ticket.
     */
    long countByTicketId(Long ticketId);

    // ====================== Requêtes par Commentaire ======================

    /**
     * Trouve les pièces jointes d'un commentaire.
     */
    List<SupportTicketAttachment> findByCommentId(Long commentId);

    // ====================== Requêtes par Type de Fichier ======================

    /**
     * Trouve les pièces jointes par type de contenu (ex: "image/png").
     */
    List<SupportTicketAttachment> findByContentType(String contentType);

    // ====================== Requêtes de Suppression ======================

    /**
     * Supprime toutes les pièces jointes d'un ticket.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM SupportTicketAttachment a WHERE a.ticketId = :ticketId")
    void deleteByTicketId(@Param("ticketId") Long ticketId);

    /**
     * Supprime les pièces jointes d'un commentaire.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM SupportTicketAttachment a WHERE a.commentId = :commentId")
    void deleteByCommentId(@Param("commentId") Long commentId);

    /**
     * Supprime une pièce jointe par son ID.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM SupportTicketAttachment a WHERE a.id = :id")
    void deleteById(@Param("id") Long id);

    // ====================== Requêtes Statistiques ======================

    /**
     * Compte les pièces jointes par ticket.
     */
    @Query("SELECT a.ticketId, COUNT(a) as count FROM SupportTicketAttachment a GROUP BY a.ticketId")
    List<Object[]> countByTicketId();

    /**
     * Compte les pièces jointes par type de contenu.
     */
    @Query("SELECT a.contentType, COUNT(a) as count FROM SupportTicketAttachment a GROUP BY a.contentType")
    List<Object[]> countByContentType();

    // ====================== Requêtes par Taille ======================

    /**
     * Trouve les pièces jointes dont la taille dépasse un seuil.
     */
    @Query("SELECT a FROM SupportTicketAttachment a WHERE a.fileSize > :size")
    List<SupportTicketAttachment> findByFileSizeGreaterThan(@Param("size") long size);

    /**
     * Trouve les pièces jointes dont la taille est inférieure à un seuil.
     */
    @Query("SELECT a FROM SupportTicketAttachment a WHERE a.fileSize < :size")
    List<SupportTicketAttachment> findByFileSizeLessThan(@Param("size") long size);
}
