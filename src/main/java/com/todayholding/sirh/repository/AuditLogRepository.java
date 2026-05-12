package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Méthodes de base
    List<AuditLog> findByUserId(Long userId);
    List<AuditLog> findByEntityType(String entityType);
    List<AuditLog> findByAction(String action);
    List<AuditLog> findByEntityId(Long entityId);

    // Méthodes avec pagination
    Page<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<AuditLog> findByEntityTypeOrderByCreatedAtDesc(String entityType, Pageable pageable);
    Page<AuditLog> findByActionOrderByCreatedAtDesc(String action, Pageable pageable);
    Page<AuditLog> findByEntityIdOrderByCreatedAtDesc(Long entityId, Pageable pageable);

    // Méthodes par plage de dates
    @Query("SELECT al FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate ORDER BY al.createdAt DESC")
    List<AuditLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate")
    Page<AuditLog> findByCreatedAtBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    // Méthodes combinées
    @Query("SELECT al FROM AuditLog al WHERE " +
            "(:userId IS NULL OR al.user.id = :userId) AND " +
            "(:entityType IS NULL OR al.entityType = :entityType) AND " +
            "(:action IS NULL OR al.action = :action) AND " +
            "(:entityId IS NULL OR al.entityId = :entityId) AND " +
            "al.createdAt BETWEEN :startDate AND :endDate ORDER BY al.createdAt DESC")
    List<AuditLog> searchAuditLogs(
            @Param("userId") Long userId,
            @Param("entityType") String entityType,
            @Param("action") String action,
            @Param("entityId") Long entityId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al FROM AuditLog al WHERE " +
            "(:userId IS NULL OR al.user.id = :userId) AND " +
            "(:entityType IS NULL OR al.entityType = :entityType) AND " +
            "(:action IS NULL OR al.action = :action) AND " +
            "(:entityId IS NULL OR al.entityId = :entityId) AND " +
            "al.createdAt BETWEEN :startDate AND :endDate")
    Page<AuditLog> searchAuditLogs(
            @Param("userId") Long userId,
            @Param("entityType") String entityType,
            @Param("action") String action,
            @Param("entityId") Long entityId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    // Méthodes pour les dernières actions
    @Query("SELECT al FROM AuditLog al ORDER BY al.createdAt DESC LIMIT 10")
    List<AuditLog> findLast10AuditLogs();

    @Query("SELECT al FROM AuditLog al WHERE al.user.id = :userId ORDER BY al.createdAt DESC LIMIT 10")
    List<AuditLog> findLast10AuditLogsByUserId(@Param("userId") Long userId);

    // Méthodes pour les statistiques
    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.createdAt >= :startDate")
    long countSince(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT al.action as action, COUNT(al) as count FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate GROUP BY al.action")
    List<Object[]> countByAction(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al.entityType as entityType, COUNT(al) as count FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate GROUP BY al.entityType")
    List<Object[]> countByEntityType(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT al.user.id as userId, COUNT(al) as count FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate GROUP BY al.user.id")
    List<Object[]> countByUser(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Méthodes pour les actions spécifiques
    @Query("SELECT al FROM AuditLog al WHERE al.action LIKE %:action% ORDER BY al.createdAt DESC")
    List<AuditLog> findByActionContaining(@Param("action") String action);

    @Query("SELECT al FROM AuditLog al WHERE al.entityType LIKE %:entityType% ORDER BY al.createdAt DESC")
    List<AuditLog> findByEntityTypeContaining(@Param("entityType") String entityType);

    // Méthodes pour les IP spécifiques
    @Query("SELECT al FROM AuditLog al WHERE al.ipAddress = :ipAddress ORDER BY al.createdAt DESC")
    List<AuditLog> findByIpAddress(@Param("ipAddress") String ipAddress);

    @Query("SELECT DISTINCT al.ipAddress FROM AuditLog al WHERE al.createdAt BETWEEN :startDate AND :endDate")
    List<String> findDistinctIpAddresses(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    long deleteByCreatedAtBefore(LocalDateTime threshold);

    Collection<AuditLog> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}