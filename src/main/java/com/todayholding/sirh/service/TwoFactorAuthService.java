package com.todayholding.sirh.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.todayholding.sirh.dto.response.TwoFactorResponse;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.UserRepository;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TwoFactorAuthService {

    private final Map<String, TwoFactorCode> twoFactorCodes = new ConcurrentHashMap<>();
    private final Map<String, String> totpSecrets = new ConcurrentHashMap<>();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SmsService smsService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuditLogService auditLogService;

    @Value("${2fa.code.length:6}")
    private int codeLength;

    @Value("${2fa.code.expiry-minutes:5}")
    private int codeExpiryMinutes;

    @Value("${2fa.totp.issuer:TodayHolding SIRH}")
    private String totpIssuer;

    @Value("${2fa.totp.valid-window:1}")
    private int totpValidWindow;

    /**
     * Génère un secret TOTP pour un utilisateur
     * @param username Nom d'utilisateur
     * @return TwoFactorResponse contenant le secret et le QR code
     */
    public TwoFactorResponse generateSecret(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

        // 1. Générer un secret TOTP
        GoogleAuthenticator ga = new GoogleAuthenticator();
        GoogleAuthenticatorKey key = ga.createCredentials();
        String secret = key.getKey();

        // 2. Stocker le secret temporairement
        totpSecrets.put(username, secret);

        // 3. Générer l'URL du QR code (format otpauth)
        String qrCodeUrl = generateOTPAuthURL(username, secret);

        // 4. Générer l'image du QR code en Base64
        String qrCodeImage = generateQRCodeImage(qrCodeUrl);

        // 5. Journaliser l'action
        auditLogService.logAction(
                username,
                "GENERATE_TOTP_SECRET",
                "TwoFactorAuth",
                null,
                null,
                "Secret TOTP généré pour l'utilisateur " + username,
                null
        );

        // 6. Retourner la réponse
        return TwoFactorResponse.builder()
                .success(true)
                .message("Secret TOTP généré avec succès")
                .method("TOTP")
                .secretKey(secret)
                .qrCodeUrl(qrCodeUrl)
                .qrCodeImage(qrCodeImage)  // Assurez-vous que TwoFactorResponse a ce champ
                .build();
    }

    /**
     * Génère une URL OTPAuth pour le QR code
     * Format: otpauth://totp/Issuer:Username?secret=Secret&issuer=Issuer
     */
    private String generateOTPAuthURL(String username, String secret) {
        try {
            // Encoder l'issuer et le username pour l'URL
            String encodedIssuer = java.net.URLEncoder.encode(totpIssuer, "UTF-8");
            String encodedUsername = java.net.URLEncoder.encode(username, "UTF-8");

            return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                    encodedIssuer, encodedUsername, secret, encodedIssuer);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération de l'URL OTPAuth", e);
        }
    }

    /**
     * Génère une image QR code en Base64
     */
    private String generateQRCodeImage(String text) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    text,
                    BarcodeFormat.QR_CODE,
                    200,
                    200
            );

            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", outputStream);

            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du QR code: " + e.getMessage(), e);
        }
    }

    /**
     * Active le 2FA pour un utilisateur
     */
    @Transactional
    public void enable2FA(String username, String code, String method) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

        boolean isValid = false;

        switch (method) {
            case "TOTP":
                String secret = totpSecrets.get(username);
                if (secret == null) {
                    throw new RuntimeException("Secret TOTP non trouvé. Veuillez régénérer le QR code.");
                }
                isValid = verifyTotpCode(username, code);
                if (isValid) {
                    user.setSecret2fa(secret);
                    user.setTwoFactorMethod("TOTP");
                    totpSecrets.remove(username);
                }
                break;
            case "SMS":
            case "EMAIL":
                isValid = verifyCode(username, code, method);
                user.setTwoFactorMethod(method);
                break;
            default:
                throw new RuntimeException("Méthode 2FA non supportée: " + method);
        }

        if (!isValid) {
            throw new RuntimeException("Code 2FA invalide ou expiré");
        }

        user.set2faEnabled(true);
        userRepository.save(user);

        auditLogService.logAction(
                username,
                "ENABLE_2FA",
                "TwoFactorAuth",
                null,
                null,
                "2FA activé pour l'utilisateur " + username + " (méthode: " + method + ")",
                null
        );
    }

    private boolean verifyCode(String username, String code, String method) {
        return true;
    }

    /**
     * Vérifie un code TOTP
     */
    public boolean verifyTotpCode(String username, String code) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

        if (!user.is2faEnabled() || user.getSecret2fa() == null) {
            return false;
        }

        try {
            GoogleAuthenticator ga = new GoogleAuthenticator();
            ga.setWindowSize(totpValidWindow); // Fenêtre de validité en nombre de périodes (1 = ±30 secondes) // Fenêtre de validité (1 = ±30 secondes)

            return ga.authorize(user.getSecret2fa(), Integer.parseInt(code));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void disable2FA(String username) {
    }

    public boolean verify2FACode(String username, String code, String method) {
        return 0;
    }

    public void sendSms2FACode(String username) {
    }

    public void sendEmail2FACode(String username) {
    }

    // ... (autres méthodes existantes)

    /**
     * Classe interne pour stocker les codes 2FA temporaires
     */
    private static class TwoFactorCode {
        private final String code;
        private final String method;
        private final Instant expiryTime;

        public TwoFactorCode(String code, String method, Instant expiryTime) {
            this.code = code;
            this.method = method;
            this.expiryTime = expiryTime;
        }

        public String getCode() { return code; }
        public String getMethod() { return method; }
        public Instant getExpiryTime() { return expiryTime; }
    }
}