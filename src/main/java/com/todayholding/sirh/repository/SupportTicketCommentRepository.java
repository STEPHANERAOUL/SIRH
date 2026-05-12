package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.SupportTicketComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des commentaires des tickets de support.
 * Permet de rechercher, filtrer et paginer les commentaires par ticket, utilisateur, etc.
 */
@Repository
public interface SupportTicketCommentRepository extends JpaRepository<SupportTicketComment, Long> {

    // ====================== Requêtes de Base ======================

    /**
     * Trouve un commentaire par son ID.
     */
    Optional<SupportTicketComment> findById(Long id);

    /**
     * Trouve tous les commentaires avec pagination.
     */
    Page<SupportTicketComment> findAll(Pageable pageable);

    // ====================== Requêtes par Ticket ======================

    /**
     * Trouve les commentaires d'un ticket.
     */
    List<SupportTicketComment> findByTicketId(Long ticketId);

    /**
     * Trouve les commentaires d'un ticket avec pagination.
     */
    Page<SupportTicketComment> findByTicketId(Long ticketId, Pageable pageable);

    /**
     * Compte les commentaires d'un ticket.
     */
    long countByTicketId(Long ticketId);

    // ====================== Requêtes par Utilisateur ======================

    /**
     * Trouve les commentaires créés par un utilisateur.
     */
    List<SupportTicketComment> findByCreatedBy(String createdBy);

    /**
     * Trouve les commentaires créés par un utilisateur avec pagination.
     */
    Page<SupportTicketComment> findByCreatedBy(String createdBy, Pageable pageable);

    // ====================== Requêtes par Date ======================

    /**
     * Trouve les commentaires créés entre deux dates.
     */
    List<SupportTicketComment> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // ====================== Requêtes de Recherche ======================

    /**
     * Recherche des commentaires par contenu.
     */
    @Query("SELECT c FROM SupportTicketComment c WHERE LOWER(c.comment) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<SupportTicketComment> searchByComment(@Param("query") String query, Pageable pageable);

    // ====================== Requêtes de Suppression ======================

    /**
     * Supprime tous les commentaires d'un ticket.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM SupportTicketComment c WHERE c.ticketId = :ticketId")
    void deleteByTicketId(@Param("ticketId") Long ticketId);

    /**
     * Supprime les commentaires créés par un utilisateur.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM SupportTicketComment c WHERE c.createdBy = :createdBy")
    void deleteByCreatedBy(@Param("createdBy") String createdBy);

    // ====================== Requêtes Statistiques ======================

    /**
     * Compte les commentaires par ticket.
     */
    @Query("SELECT c.ticketId, COUNT(c) as count FROM SupportTicketComment c GROUP BY c.ticketId")
    List<Object[]> countByTicketId();

    /**
     * Compte les commentaires par utilisateur.
     */
    @Query("SELECT c.createdBy, COUNT(c) as count FROM SupportTicketComment c GROUP BY c.createdBy")
    List<Object[]> countByCreatedBy();
}