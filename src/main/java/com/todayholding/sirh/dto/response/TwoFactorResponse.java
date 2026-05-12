package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Réponse pour les opérations liées au 2FA.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TwoFactorResponse {
    private boolean success;
    private String message;
    private String username;     // Nom d'utilisateur
    private String qrCodeUrl; // URL du QR code (otpauth://...)
    private String secretKey;   // Secret TOTP (à garder sécurisé)
    private String recoveryCodes;
    private boolean isEnabled;
    private String method; // TOTP, SMS, EMAIL
    private String qrCodeImage; // Image du QR code en Base64
    private String issuer; // Nom de l'application
}



