package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.DeviceToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {

    // Trouver les tokens par utilisateur
    List<DeviceToken> findByUserId(Long userId);

    // Trouver les tokens par utilisateur avec pagination
    Page<DeviceToken> findByUserId(Long userId, Pageable pageable);

    // Trouver les tokens par token (pour vérifier l'unicité)
    Optional<DeviceToken> findByToken(String token);

    // Trouver les tokens par plateforme
    List<DeviceToken> findByPlatform(String platform);

    // Trouver les tokens par type
    List<DeviceToken> findByType(String type);

    // Trouver les tokens actifs
    List<DeviceToken> findByIsActiveTrue();

    // Trouver les tokens inactifs
    List<DeviceToken> findByIsActiveFalse();

    // Trouver les tokens par date de création
    List<DeviceToken> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les tokens par date de dernière utilisation
    List<DeviceToken> findByLastUsedAtBetween(LocalDateTime start, LocalDateTime end);

    // Compter les tokens par utilisateur
    @Query("SELECT d.userId, COUNT(d) as count FROM DeviceToken d GROUP BY d.userId")
    List<Object[]> countByUserId();

    // Compter les tokens par plateforme
    @Query("SELECT d.platform, COUNT(d) as count FROM DeviceToken d GROUP BY d.platform")
    List<Object[]> countByPlatform();

    // Compter les tokens par type
    @Query("SELECT d.type, COUNT(d) as count FROM DeviceToken d GROUP BY d.type")
    List<Object[]> countByType();

    // Vérifier si un token existe
    boolean existsByToken(String token);

    // Supprimer les tokens inactifs
    void deleteByIsActiveFalse();

    // Supprimer les tokens d'un utilisateur
    void deleteByUserId(Long userId);

    // Supprimer un token spécifique
    void deleteByToken(String token);

    // Trouver les tokens non utilisés depuis une date
    @Query("SELECT d FROM DeviceToken d WHERE d.lastUsedAt IS NULL OR d.lastUsedAt < :threshold")
    List<DeviceToken> findUnusedTokensSince(@Param("threshold") LocalDateTime threshold);

    long countDistinctByUserId();
}
