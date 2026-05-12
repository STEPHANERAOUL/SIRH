package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des tickets de support.
 * Permet de rechercher, filtrer et paginer les tickets par statut, priorité, catégorie, etc.
 */
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    // ====================== Requêtes de Base ======================

    /**
     * Trouve un ticket par son ID.
     */
    Optional<SupportTicket> findById(Long id);

    /**
     * Trouve tous les tickets avec pagination.
     */
    Page<SupportTicket> findAll(Pageable pageable);

    // ====================== Requêtes par Statut ======================

    /**
     * Trouve les tickets par statut.
     */
    Page<SupportTicket> findByStatus(String status, Pageable pageable);

    /**
     * Trouve les tickets par statut (sans pagination).
     */
    List<SupportTicket> findByStatus(String status);

    /**
     * Compte les tickets par statut.
     */
    @Query("SELECT s.status, COUNT(s) as count FROM SupportTicket s GROUP BY s.status")
    List<Object[]> countByStatus();

    // ====================== Requêtes par Priorité ======================

    /**
     * Trouve les tickets par priorité.
     */
    Page<SupportTicket> findByPriority(String priority, Pageable pageable);

    /**
     * Trouve les tickets par priorité (sans pagination).
     */
    List<SupportTicket> findByPriority(String priority);

    /**
     * Compte les tickets par priorité.
     */
    @Query("SELECT s.priority, COUNT(s) as count FROM SupportTicket s GROUP BY s.priority")
    List<Object[]> countByPriority();

    // ====================== Requêtes par Catégorie/Type ======================

    /**
     * Trouve les tickets par catégorie.
     */
    Page<SupportTicket> findByCategory(String category, Pageable pageable);

    /**
     * Trouve les tickets par type.
     */
    Page<SupportTicket> findByType(String type, Pageable pageable);

    /**
     * Compte les tickets par catégorie.
     */
    @Query("SELECT s.category, COUNT(s) as count FROM SupportTicket s GROUP BY s.category")
    List<Object[]> countByCategory();

    /**
     * Compte les tickets par type.
     */
    @Query("SELECT s.type, COUNT(s) as count FROM SupportTicket s GROUP BY s.type")
    List<Object[]> countByType();

    // ====================== Requêtes par Demandeur/Assigné ======================

    /**
     * Trouve les tickets par ID du demandeur.
     */
    Page<SupportTicket> findByRequesterId(Long requesterId, Pageable pageable);

    /**
     * Trouve les tickets par ID de l'assigné.
     */
    Page<SupportTicket> findByAssignedToId(Long assignedToId, Pageable pageable);

    /**
     * Compte les tickets par demandeur.
     */
    @Query("SELECT s.requesterId, COUNT(s) as count FROM SupportTicket s GROUP BY s.requesterId")
    List<Object[]> countByRequesterId();

    /**
     * Compte les tickets par assigné.
     */
    @Query("SELECT s.assignedToId, COUNT(s) as count FROM SupportTicket s GROUP BY s.assignedToId")
    List<Object[]> countByAssignedToId();

    // ====================== Requêtes par Date ======================

    /**
     * Trouve les tickets créés entre deux dates.
     */
    Page<SupportTicket> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * Trouve les tickets résolus entre deux dates.
     */
    Page<SupportTicket> findByResolvedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * Trouve les tickets fermés entre deux dates.
     */
    Page<SupportTicket> findByClosedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    // ====================== Requêtes Combinaisons ======================

    /**
     * Trouve les tickets par statut et priorité.
     */
    Page<SupportTicket> findByStatusAndPriority(String status, String priority, Pageable pageable);

    /**
     * Trouve les tickets par statut et ID de l'assigné.
     */
    Page<SupportTicket> findByStatusAndAssignedToId(String status, Long assignedToId, Pageable pageable);

    /**
     * Trouve les tickets par priorité et ID de l'assigné.
     */
    Page<SupportTicket> findByPriorityAndAssignedToId(String priority, Long assignedToId, Pageable pageable);

    /**
     * Trouve les tickets par statut, priorité et ID de l'assigné.
     */
    Page<SupportTicket> findByStatusAndPriorityAndAssignedToId(
            String status, String priority, Long assignedToId, Pageable pageable);

    // ====================== Requêtes de Recherche ======================

    /**
     * Recherche des tickets par sujet ou description.
     */
    @Query("SELECT s FROM SupportTicket s WHERE " +
            "LOWER(s.subject) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<SupportTicket> searchBySubjectOrDescription(@Param("query") String query, Pageable pageable);

    // ====================== Requêtes Spécifiques ======================

    /**
     * Trouve les tickets non assignés.
     */
    @Query("SELECT s FROM SupportTicket s WHERE s.assignedToId IS NULL AND s.status = 'OPEN'")
    Page<SupportTicket> findUnassignedTickets(Pageable pageable);

    /**
     * Trouve les tickets en attente depuis plus de X jours.
     */
    @Query("SELECT s FROM SupportTicket s WHERE s.status = 'OPEN' AND s.createdAt < :threshold")
    List<SupportTicket> findStaleTickets(@Param("threshold") LocalDateTime threshold);

    /**
     * Trouve les tickets résolus récemment (derniers 7 jours).
     */
    @Query("SELECT s FROM SupportTicket s WHERE s.status = 'RESOLVED' AND s.resolvedAt >= :threshold")
    List<SupportTicket> findRecentlyResolvedTickets(@Param("threshold") LocalDateTime threshold);

    /**
     * Trouve les tickets fermés récemment (derniers 7 jours).
     */
    @Query("SELECT s FROM SupportTicket s WHERE s.status = 'CLOSED' AND s.closedAt >= :threshold")
    List<SupportTicket> findRecentlyClosedTickets(@Param("threshold") LocalDateTime threshold);

    // ====================== Requêtes de Mise à Jour ======================

    /**
     * Met à jour le statut d'un ticket.
     */
    @Transactional
    @Modifying
    @Query("UPDATE SupportTicket s SET s.status = :status, s.updatedAt = :updatedAt, s.updatedBy = :updatedBy WHERE s.id = :id")
    void updateStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("updatedAt") LocalDateTime updatedAt,
            @Param("updatedBy") String updatedBy
    );

    /**
     * Assigne un ticket à un utilisateur.
     */
    @Transactional
    @Modifying
    @Query("UPDATE SupportTicket s SET s.assignedToId = :assignedToId, s.status = 'IN_PROGRESS', " +
            "s.updatedAt = :updatedAt, s.updatedBy = :updatedBy WHERE s.id = :id")
    void assignTicket(
            @Param("id") Long id,
            @Param("assignedToId") Long assignedToId,
            @Param("updatedAt") LocalDateTime updatedAt,
            @Param("updatedBy") String updatedBy
    );

    // ====================== Requêtes Statistiques ======================

    /**
     * Récupère le temps moyen de résolution des tickets.
     */
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, s.createdAt, s.resolvedAt)) FROM SupportTicket s WHERE s.status = 'RESOLVED'")
    Double getAverageResolutionTimeHours();

    /**
     * Récupère le taux de résolution des tickets.
     */
    @Query("SELECT (COUNT(s) * 100.0 / (SELECT COUNT(*) FROM SupportTicket)) FROM SupportTicket s WHERE s.status IN ('RESOLVED', 'CLOSED')")
    Double getResolutionRate();

    // ====================== Requêtes par Tags ======================

    /**
     * Trouve les tickets contenant un tag spécifique.
     */
    @Query("SELECT s FROM SupportTicket s WHERE :tag MEMBER OF s.tags")
    Page<SupportTicket> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * Trouve les tickets contenant tous les tags spécifiés.
     */
    @Query("SELECT s FROM SupportTicket s WHERE :tags IS NOT EMPTY AND SIZE(s.tags) >= SIZE(:tags) AND " +
            "NOT EXISTS (SELECT 1 FROM s.tags t WHERE t NOT IN :tags)")
    Page<SupportTicket> findByAllTags(@Param("tags") List<String> tags, Pageable pageable);

    // ====================== Requêtes par Période ======================

    /**
     * Trouve les tickets créés aujourd'hui.
     */
    @Query("SELECT s FROM SupportTicket s WHERE DATE(s.createdAt) = DATE(:today)")
    List<SupportTicket> findTodayTickets(@Param("today") LocalDate today);

    /**
     * Trouve les tickets créés cette semaine.
     */
    @Query("SELECT s FROM SupportTicket s WHERE YEARWEEK(s.createdAt, 1) = YEARWEEK(:today, 1)")
    List<SupportTicket> findThisWeekTickets(@Param("today") LocalDate today);

    /**
     * Trouve les tickets créés ce mois.
     */
    @Query("SELECT s FROM SupportTicket s WHERE YEAR(s.createdAt) = YEAR(:today) AND MONTH(s.createdAt) = MONTH(:today)")
    List<SupportTicket> findThisMonthTickets(@Param("today") LocalDate today);

    Page<SupportTicket> findByRequesterIdAndStatus(Long id, String status, Pageable pageable);
}