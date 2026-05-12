package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse après une connexion réussie avec JWT.
 * Inclut :
 * - Token JWT
 * - Type de token (Bearer)
 * - Informations utilisateur
 * - Rôles de l'utilisateur
 * - Statut 2FA
 * - Date d'expiration
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private List<String> roles;
    private boolean requires2fa;
    private String refreshToken;
    private LocalDateTime tokenExpiry;
    private LocalDateTime refreshTokenExpiry;
    private String twoFactorMethod; // TOTP, SMS, EMAIL
    private String qrCodeUrl; // Pour l'activation du 2FA
}