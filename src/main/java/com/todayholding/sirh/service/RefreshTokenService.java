package com.todayholding.sirh.service;

import com.todayholding.sirh.model.RefreshToken;
import com.todayholding.sirh.repository.RefreshTokenRepository;
import com.todayholding.sirh.repository.UserRepository;
import com.todayholding.sirh.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private AuditLogService auditLogService;

    @Value("${jwt.refresh-expiration:604800000}") // 7 jours en millisecondes
    private int refreshExpirationInMs;

    /**
     * Crée un nouveau refresh token pour un utilisateur.
     */
    @Transactional
    public String createRefreshToken(Long userId, String ipAddress, String userAgent) {
        // Révoquer les anciens refresh tokens de l'utilisateur
        revokeAllRefreshTokens(userId);

        // Générer un nouveau refresh token
        String token = jwtTokenProvider.generateRefreshToken(
                userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"))
        );

        // Sauvegarder le refresh token dans la base de données
        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .token(token)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .isRevoked(false)
                .createdAt(LocalDateTime.now())
                .expiryTime(LocalDateTime.now().plusSeconds(refreshExpirationInMs / 1000))
                .build();

        refreshTokenRepository.save(refreshToken);

        auditLogService.logAction(
                userRepository.findById(userId).map(u -> u.getUsername()).orElse("UNKNOWN"),
                "CREATE_REFRESH_TOKEN",
                "RefreshToken",
                refreshToken.getId(),
                null,
                "Refresh token créé pour l'utilisateur " + userId,
                null
        );

        return token;
    }

    /**
     * Valide un refresh token.
     */
    public boolean validateRefreshToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(refreshToken -> !refreshToken.isRevoked() &&
                        refreshToken.getExpiryTime().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    /**
     * Récupère l'ID de l'utilisateur associé à un refresh token.
     */
    public Long getUserIdByRefreshToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(RefreshToken::getUserId)
                .orElseThrow(() -> new RuntimeException("Refresh token invalide ou expiré"));
    }

    /**
     * Révoque un refresh token.
     */
    @Transactional
    public void revokeRefreshToken(String token, String username) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token non trouvé"));

        refreshToken.setRevoked(true);
        refreshToken.setRevokedAt(LocalDateTime.now());
        refreshToken.setRevokedBy(username);

        refreshTokenRepository.save(refreshToken);

        auditLogService.logAction(
                username,
                "REVOKE_REFRESH_TOKEN",
                "RefreshToken",
                refreshToken.getId(),
                null,
                "Refresh token révoqué pour l'utilisateur " + refreshToken.getUserId(),
                null
        );
    }

    /**
     * Révoque tous les refresh tokens d'un utilisateur.
     */
    @Transactional
    public void revokeAllRefreshTokens(Long userId) {
        List<RefreshToken> refreshTokens = refreshTokenRepository.findByUserId(userId);

        refreshTokens.forEach(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(LocalDateTime.now());
            refreshToken.setRevokedBy("SYSTEM");
        });

        refreshTokenRepository.saveAll(refreshTokens);

        auditLogService.logAction(
                userRepository.findById(userId).map(u -> u.getUsername()).orElse("UNKNOWN"),
                "REVOKE_ALL_REFRESH_TOKENS",
                "RefreshToken",
                null,
                null,
                "Tous les refresh tokens révoqués pour l'utilisateur " + userId,
                null
        );
    }

    /**
     * Révoque tous les refresh tokens.
     */
    @Transactional
    public void revokeAllRefreshTokens() {
        List<RefreshToken> refreshTokens = refreshTokenRepository.findAll();

        refreshTokens.forEach(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(LocalDateTime.now());
            refreshToken.setRevokedBy("SYSTEM");
        });

        refreshTokenRepository.saveAll(refreshTokens);

        auditLogService.logAction(
                "SYSTEM",
                "REVOKE_ALL_REFRESH_TOKENS_GLOBALLY",
                "RefreshToken",
                null,
                null,
                "Tous les refresh tokens du système révoqués",
                null
        );
    }

    /**
     * Récupère tous les refresh tokens.
     */
    public List<Map<String, Object>> getAllRefreshTokens() {
        return refreshTokenRepository.findAll().stream()
                .map(this::mapToRefreshTokenMap)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les refresh tokens d'un utilisateur.
     */
    public List<Map<String, Object>> getRefreshTokensByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return refreshTokenRepository.findByUserId(user.getId()).stream()
                .map(this::mapToRefreshTokenMap)
                .collect(Collectors.toList());
    }

    /**
     * Récupère le nombre de refresh tokens actifs.
     */
    public long getRefreshTokenCount() {
        return refreshTokenRepository.countByIsRevokedFalseAndExpiryTimeAfter(LocalDateTime.now());
    }

    /**
     * Nettoie les refresh tokens expirés.
     */
    @Transactional
    public void cleanupExpiredRefreshTokens() {
        List<RefreshToken> expiredTokens = refreshTokenRepository
                .findByExpiryTimeBeforeAndIsRevokedFalse(LocalDateTime.now());

        expiredTokens.forEach(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(LocalDateTime.now());
            refreshToken.setRevokedBy("SYSTEM");
        });

        refreshTokenRepository.saveAll(expiredTokens);

        auditLogService.logAction(
                "SYSTEM",
                "CLEANUP_EXPIRED_REFRESH_TOKENS",
                "RefreshToken",
                null,
                null,
                "Nettoyage des refresh tokens expirés: " + expiredTokens.size() + " tokens",
                null
        );
    }

    /**
     * Convertit une entité RefreshToken en Map pour la réponse.
     */
    private Map<String, Object> mapToRefreshTokenMap(RefreshToken refreshToken) {
        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put("id", refreshToken.getId());
        tokenMap.put("token", refreshToken.getToken());
        tokenMap.put("userId", refreshToken.getUserId());
        tokenMap.put("username", user.getUsername());
        tokenMap.put("userName", user.getFirstName() + " " + user.getLastName());
        tokenMap.put("ipAddress", refreshToken.getIpAddress());
        tokenMap.put("userAgent", refreshToken.getUserAgent());
        tokenMap.put("isRevoked", refreshToken.isRevoked());
        tokenMap.put("createdAt", refreshToken.getCreatedAt());
        tokenMap.put("expiryTime", refreshToken.getExpiryTime());
        tokenMap.put("revokedAt", refreshToken.getRevokedAt());
        tokenMap.put("revokedBy", refreshToken.getRevokedBy());
        return tokenMap;
    }
}
