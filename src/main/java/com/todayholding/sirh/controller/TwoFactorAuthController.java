package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.TwoFactorEnableRequest;
import com.todayholding.sirh.dto.request.TwoFactorVerifyRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.MessageResponse;
import com.todayholding.sirh.dto.response.TwoFactorResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.TwoFactorAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/2fa")
@Tag(name = "2FA", description = "Endpoints pour la gestion de l'authentification à deux facteurs")
public class TwoFactorAuthController {
    @Autowired
    private TwoFactorAuthService twoFactorAuthService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Générer un secret pour le 2FA", description = "Génère un secret et un QR code pour l'authentification à deux facteurs")
    @GetMapping("/setup")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<TwoFactorResponse>> setupTwoFactor(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            TwoFactorResponse response = twoFactorAuthService.generateSecret(username);

            auditLogService.logAction(
                    username,
                    "2FA_SETUP",
                    "2FA",
                    null,
                    null,
                    "Génération du secret 2FA pour l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Secret 2FA généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la génération du secret 2FA: " + e.getMessage(), "2FA_SETUP_FAILED")
            );
        }
    }

    @Operation(summary = "Activer le 2FA", description = "Active l'authentification à deux facteurs avec le code de vérification")
    @PostMapping("/enable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> enableTwoFactor(
            @Valid @RequestBody TwoFactorEnableRequest request,
            HttpServletRequest httpRequest) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            twoFactorAuthService.enable2FA(username, request.getCode(), request.getMethod());

            auditLogService.logAction(
                    username,
                    "ENABLE_2FA",
                    "2FA",
                    null,
                    null,
                    "2FA activé avec succès pour l'utilisateur: " + username,
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("2FA activé avec succès", new MessageResponse("2FA activé avec succès")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation du 2FA: " + e.getMessage(), "2FA_ENABLE_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver le 2FA", description = "Désactive l'authentification à deux facteurs")
    @PostMapping("/disable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> disableTwoFactor(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            twoFactorAuthService.disable2FA(username);

            auditLogService.logAction(
                    username,
                    "DISABLE_2FA",
                    "2FA",
                    null,
                    null,
                    "2FA désactivé avec succès pour l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("2FA désactivé avec succès", new MessageResponse("2FA désactivé avec succès")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la désactivation du 2FA: " + e.getMessage(), "2FA_DISABLE_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier le code 2FA", description = "Vérifie un code 2FA pour l'utilisateur connecté")
    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> verifyTwoFactorCode(
            @Valid @RequestBody TwoFactorVerifyRequest request,
            HttpServletRequest httpRequest) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            boolean isValid = twoFactorAuthService.verify2FACode(username, request.getCode(), request.getMethod());

            if (isValid) {
                auditLogService.logAction(
                        username,
                        "VERIFY_2FA",
                        "2FA",
                        null,
                        null,
                        "Code 2FA vérifié avec succès pour l'utilisateur: " + username,
                        httpRequest
                );
                return ResponseEntity.ok(ApiResponse.success("Code 2FA valide", new MessageResponse("Code 2FA valide")));
            } else {
                auditLogService.logAction(
                        username,
                        "INVALID_2FA_CODE",
                        "2FA",
                        null,
                        null,
                        "Code 2FA invalide pour l'utilisateur: " + username,
                        httpRequest
                );
                return ResponseEntity.badRequest().body(
                        ApiResponse.error("Code 2FA invalide", "INVALID_2FA_CODE")
                );
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la vérification du code 2FA: " + e.getMessage(), "2FA_VERIFY_FAILED")
            );
        }
    }

    @Operation(summary = "Envoyer un code 2FA par SMS", description = "Envoie un code 2FA par SMS à l'utilisateur connecté")
    @PostMapping("/send-sms-code")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> sendSms2FACode(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            twoFactorAuthService.sendSms2FACode(username);

            auditLogService.logAction(
                    username,
                    "SEND_SMS_2FA_CODE",
                    "2FA",
                    null,
                    null,
                    "Code 2FA envoyé par SMS à l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Code 2FA envoyé par SMS",
                    new MessageResponse("Code 2FA envoyé par SMS")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi du code SMS: " + e.getMessage(), "SEND_SMS_2FA_FAILED")
            );
        }
    }

    @Operation(summary = "Envoyer un code 2FA par Email", description = "Envoie un code 2FA par email à l'utilisateur connecté")
    @PostMapping("/send-email-code")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> sendEmail2FACode(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            twoFactorAuthService.sendEmail2FACode(username);

            auditLogService.logAction(
                    username,
                    "SEND_EMAIL_2FA_CODE",
                    "2FA",
                    null,
                    null,
                    "Code 2FA envoyé par email à l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Code 2FA envoyé par email",
                    new MessageResponse("Code 2FA envoyé par email")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi du code email: " + e.getMessage(), "SEND_EMAIL_2FA_FAILED")
            );
        }
    }
}