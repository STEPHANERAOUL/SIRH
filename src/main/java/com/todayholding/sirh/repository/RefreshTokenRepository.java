package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Trouver un refresh token par son token
    Optional<RefreshToken> findByToken(String token);

    // Trouver les refresh tokens par utilisateur
    List<RefreshToken> findByUserId(Long userId);

    // Trouver les refresh tokens non révoqués
    List<RefreshToken> findByIsRevokedFalse();

    // Trouver les refresh tokens non révoqués et non expirés
    List<RefreshToken> findByIsRevokedFalseAndExpiryTimeAfter(LocalDateTime expiryTime);

    // Trouver les refresh tokens expirés et non révoqués
    List<RefreshToken> findByExpiryTimeBeforeAndIsRevokedFalse(LocalDateTime expiryTime);

    // Trouver les refresh tokens révoqués
    List<RefreshToken> findByIsRevokedTrue();

    // Compter les refresh tokens non révoqués et non expirés
    long countByIsRevokedFalseAndExpiryTimeAfter(LocalDateTime expiryTime);

    // Supprimer les refresh tokens par utilisateur
    void deleteByUserId(Long userId);

    // Supprimer les refresh tokens expirés
    @Query("DELETE FROM RefreshToken r WHERE r.expiryTime < :now AND r.isRevoked = false")
    long deleteExpiredTokens(@Param("now") LocalDateTime now);
}