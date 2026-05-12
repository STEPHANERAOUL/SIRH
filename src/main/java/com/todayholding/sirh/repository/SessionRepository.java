package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    // Trouver une session par son ID de session
    Optional<Session> findBySessionId(String sessionId);

    // Trouver les sessions par ID d'utilisateur
    List<Session> findByUserId(Long userId);

    // Trouver les sessions par nom d'utilisateur
    List<Session> findByUsername(String username);

    // Trouver les sessions actives par ID d'utilisateur
    List<Session> findByUserIdAndIsActiveTrue(Long userId);

    // Trouver les sessions actives et non expirées par ID d'utilisateur
    @Query("SELECT s FROM Session s WHERE s.userId = :userId AND s.isActive = true AND s.expiryTime > :now")
    List<Session> findActiveSessionsByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    // Trouver toutes les sessions actives
    @Query("SELECT s FROM Session s WHERE s.isActive = true AND s.expiryTime > :now")
    List<Session> findAllActiveSessions(@Param("now") LocalDateTime now);

    // Trouver toutes les sessions actives avec pagination
    @Query("SELECT s FROM Session s WHERE s.isActive = true AND s.expiryTime > :now")
    Page<Session> findAllActiveSessions(@Param("now") LocalDateTime now, Pageable pageable);

    // Trouver les sessions expirées
    @Query("SELECT s FROM Session s WHERE s.expiryTime < :now AND s.isActive = true")
    List<Session> findExpiredSessions(@Param("now") LocalDateTime now);

    // Trouver les sessions par adresse IP
    List<Session> findByIpAddress(String ipAddress);

    // Trouver les sessions par type de device
    List<Session> findByDeviceType(String deviceType);

    // Trouver les sessions par date de création
    List<Session> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les sessions par dernière activité
    List<Session> findByLastActivityAtBetween(LocalDateTime start, LocalDateTime end);

    // Compter les sessions actives
    @Query("SELECT COUNT(s) FROM Session s WHERE s.isActive = true AND s.expiryTime > :now")
    long countActiveSessions(@Param("now") LocalDateTime now);

    // Compter les sessions par utilisateur
    @Query("SELECT s.userId, COUNT(s) as count FROM Session s WHERE s.isActive = true AND s.expiryTime > :now GROUP BY s.userId")
    List<Object[]> countActiveSessionsByUser(@Param("now") LocalDateTime now);

    // Compter les sessions par type de device
    @Query("SELECT s.deviceType, COUNT(s) as count FROM Session s WHERE s.isActive = true AND s.expiryTime > :now GROUP BY s.deviceType")
    List<Object[]> countActiveSessionsByDeviceType(@Param("now") LocalDateTime now);

    // Supprimer une session par son ID de session
    @Transactional
    @Modifying
    @Query("DELETE FROM Session s WHERE s.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);

    // Supprimer les sessions d'un utilisateur
    @Transactional
    @Modifying
    void deleteByUserId(Long userId);

    // Supprimer les sessions expirées
    @Transactional
    @Modifying
    @Query("DELETE FROM Session s WHERE s.expiryTime < :now AND s.isActive = true")
    long deleteExpiredSessions(@Param("now") LocalDateTime now);

    // Supprimer toutes les sessions actives d'un utilisateur sauf une
    @Transactional
    @Modifying
    @Query("DELETE FROM Session s WHERE s.userId = :userId AND s.sessionId != :currentSessionId AND s.isActive = true")
    void deleteOtherSessionsByUserId(@Param("userId") Long userId, @Param("currentSessionId") String currentSessionId);

    // Mettre à jour la dernière activité d'une session
    @Transactional
    @Modifying
    @Query("UPDATE Session s SET s.lastActivityAt = :lastActivityAt WHERE s.sessionId = :sessionId")
    void updateLastActivityAt(@Param("sessionId") String sessionId, @Param("lastActivityAt") LocalDateTime lastActivityAt);

    // Désactiver une session
    @Transactional
    @Modifying
    @Query("UPDATE Session s SET s.isActive = false, s.terminatedAt = :terminatedAt, s.terminatedBy = :terminatedBy, s.terminationReason = :terminationReason WHERE s.sessionId = :sessionId")
    void deactivateSession(
            @Param("sessionId") String sessionId,
            @Param("terminatedAt") LocalDateTime terminatedAt,
            @Param("terminatedBy") String terminatedBy,
            @Param("terminationReason") String terminationReason
    );

    // Désactiver toutes les sessions d'un utilisateur
    @Transactional
    @Modifying
    @Query("UPDATE Session s SET s.isActive = false, s.terminatedAt = :terminatedAt, s.terminatedBy = :terminatedBy, s.terminationReason = :terminationReason WHERE s.userId = :userId AND s.isActive = true")
    void deactivateAllSessionsByUserId(
            @Param("userId") Long userId,
            @Param("terminatedAt") LocalDateTime terminatedAt,
            @Param("terminatedBy") String terminatedBy,
            @Param("terminationReason") String terminationReason
    );

    // Trouver les sessions par nom d'utilisateur et statut
    List<Session> findByUsernameAndIsActive(String username, boolean isActive);

    Collection<Session> findByExpiryTimeAfter(LocalDateTime now);

    Collection<Session> findByUserIdAndExpiryTimeAfter(Long id, LocalDateTime now);

    long countByExpiryTimeAfter(LocalDateTime now);

    Collection<Session> countByUserIdAndExpiryTimeAfter(LocalDateTime now);

    Map<String, Long> countByDeviceTypeAndExpiryTimeAfter(LocalDateTime now);
}
