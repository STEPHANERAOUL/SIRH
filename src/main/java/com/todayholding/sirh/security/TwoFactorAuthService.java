package com.todayholding.sirh.security;

import com.todayholding.sirh.dto.response.TwoFactorResponse;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.UserRepository;
import com.todayholding.sirh.service.EmailService;
import com.todayholding.sirh.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Service pour la gestion de l'authentification à deux facteurs (2FA).
 * Supporte TOTP, SMS et Email.
 */
@Service
public class TwoFactorAuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Value("${2fa.code.length:6}")
    private int codeLength;

    @Value("${2fa.code.expiry-minutes:5}")
    private int codeExpiryMinutes;

    // Stockage temporaire des codes 2FA (en production, utiliser Redis)
    private final Map<String, TwoFactorCode> twoFactorCodes = new ConcurrentHashMap<>();

    /**
     * Génère un secret et un QR code pour l'authentification TOTP.
     */
    public TwoFactorResponse generateSecret(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // En production, utiliser une bibliothèque comme Google Authenticator
        // Pour cet exemple, on génère un secret aléatoire
        String secret = generateRandomSecret();

        // Générer un QR code (en production, utiliser une bibliothèque comme ZXing)
        String qrCodeUrl = generateQrCodeUrl(username, secret);

        return TwoFactorResponse.builder()
                .success(true)
                .message("Secret 2FA généré avec succès")
                .qrCodeUrl(qrCodeUrl)
                .secretKey(secret)
                .method("TOTP")
                .build();
    }

    /**
     * Active l'authentification à deux facteurs pour un utilisateur.
     */
    public void enable2FA(String username, String code, String method) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifier le code
        if (!verifyCode(username, code, method)) {
            throw new RuntimeException("Code 2FA invalide");
        }

        // Activer le 2FA pour l'utilisateur
        user.set2faEnabled(true);
        user.setTwoFactorMethod(method);
        user.setSecret2fa(generateRandomSecret()); // En production, utiliser le secret TOTP

        userRepository.save(user);
    }

    /**
     * Désactive l'authentification à deux facteurs pour un utilisateur.
     */
    public void disable2FA(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.set2faEnabled(false);
        user.setTwoFactorMethod(null);
        user.setSecret2fa(null);

        userRepository.save(user);
    }

    /**
     * Vérifie un code 2FA pour un utilisateur.
     */
    public boolean verify2FACode(String username, String code, String method) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!user.is2faEnabled()) {
            return false;
        }

        // Vérifier le code selon la méthode
        switch (method.toUpperCase()) {
            case "TOTP":
                // En production, utiliser une bibliothèque comme Google Authenticator
                // Pour cet exemple, on vérifie le code stocké
                return verifyStoredCode(username, code);
            case "SMS":
            case "EMAIL":
                return verifyStoredCode(username, code);
            default:
                throw new RuntimeException("Méthode 2FA non supportée: " + method);
        }
    }

    /**
     * Envoie un code 2FA par SMS.
     */
    public void sendSms2FACode(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getContact() == null || user.getContact().isEmpty()) {
            throw new RuntimeException("Aucun numéro de téléphone associé à l'utilisateur");
        }

        // Générer un code
        String code = generateRandomCode();

        // Stocker le code
        storeCode(username, code, "SMS");

        // Envoyer le code par SMS
        smsService.sendSms(
                user.getContact(),
                "Votre code de vérification 2FA pour SIRH est: " + code +
                        ". Ce code expire dans " + codeExpiryMinutes + " minutes."
        );
    }

    /**
     * Envoie un code 2FA par Email.
     */
    public void sendEmail2FACode(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new RuntimeException("Aucun email associé à l'utilisateur");
        }

        // Générer un code
        String code = generateRandomCode();

        // Stocker le code
        storeCode(username, code, "EMAIL");

        // Envoyer le code par email
        Map<String, Object> variables = new HashMap<>();
        variables.put("user", user);
        variables.put("code", code);
        variables.put("expiryMinutes", codeExpiryMinutes);

        try {
            emailService.sendTemplateEmail(
                    user.getEmail(),
                    "Votre code de vérification 2FA - SIRH",
                    "email/2fa-code",
                    variables
            );
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email 2FA: " + e.getMessage());
        }
    }

    /**
     * Génère un code aléatoire pour le 2FA.
     */
    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder(codeLength);
        for (int i = 0; i < codeLength; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * Génère un secret aléatoire pour le TOTP.
     */
    private String generateRandomSecret() {
        Random random = new Random();
        StringBuilder secret = new StringBuilder(32);
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        for (int i = 0; i < 32; i++) {
            secret.append(characters.charAt(random.nextInt(characters.length())));
        }
        return secret.toString();
    }

    /**
     * Génère une URL de QR code pour le TOTP.
     */
    private String generateQrCodeUrl(String username, String secret) {
        // En production, utiliser une bibliothèque comme Google Authenticator
        // Format: otpauth://totp/Issuer:AccountName?secret=SecretKey&issuer=Issuer
        return "otpauth://totp/TodayHolding:" + username + "?secret=" + secret + "&issuer=TodayHolding";
    }

    /**
     * Stocke un code 2FA pour un utilisateur.
     */
    private void storeCode(String username, String code, String method) {
        twoFactorCodes.put(username, new TwoFactorCode(code, method, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(codeExpiryMinutes)));
    }

    /**
     * Vérifie un code 2FA stocké.
     */
    private boolean verifyStoredCode(String username, String code) {
        TwoFactorCode storedCode = twoFactorCodes.get(username);
        if (storedCode == null) {
            return false;
        }

        // Vérifier si le code a expiré
        if (System.currentTimeMillis() > storedCode.getExpiryTime()) {
            twoFactorCodes.remove(username);
            return false;
        }

        // Vérifier si le code correspond
        if (storedCode.getCode().equals(code)) {
            twoFactorCodes.remove(username);
            return true;
        }

        return false;
    }

    /**
     * Classe interne pour stocker les codes 2FA.
     */
    private static class TwoFactorCode {
        private final String code;
        private final String method;
        private final long expiryTime;

        public TwoFactorCode(String code, String method, long expiryTime) {
            this.code = code;
            this.method = method;
            this.expiryTime = expiryTime;
        }

        public String getCode() {
            return code;
        }

        public String getMethod() {
            return method;
        }

        public long getExpiryTime() {
            return expiryTime;
        }
    }
}