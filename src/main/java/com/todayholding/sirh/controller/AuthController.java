package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.*;
import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.exception.*;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.security.CustomUserDetails;
import com.todayholding.sirh.security.JwtTokenProvider;
import com.todayholding.sirh.security.TwoFactorAuthService;
import com.todayholding.sirh.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Endpoints pour l'authentification, 2FA et SSO")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private TwoFactorAuthService twoFactorAuthService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private IntegrationService integrationService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Connexion avec identifiants", description = "Authentifie un utilisateur avec son nom d'utilisateur et mot de passe")
    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<?>> authenticateUser(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {

        try {
            // Authentification avec Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Générer le token JWT
            String jwt = jwtTokenProvider.generateToken(authentication);

            // Générer le refresh token
            String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

            // Vérifier si le 2FA est requis
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            boolean requires2fa = userDetails.is2faEnabled();

            if (requires2fa) {
                // Si le code 2FA est fourni, le vérifier
                if (loginRequest.getTwoFactorCode() != null && !loginRequest.getTwoFactorCode().isEmpty()) {
                    boolean isValid = twoFactorAuthService.verify2FACode(
                            userDetails.getUsername(),
                            loginRequest.getTwoFactorCode(),
                            loginRequest.getTwoFactorMethod() != null ?
                                    loginRequest.getTwoFactorMethod() : userDetails.getTwoFactorMethod()
                    );

                    if (!isValid) {
                        auditLogService.logAction(
                                loginRequest.getUsername(),
                                "FAILED_2FA_LOGIN",
                                "Auth",
                                null,
                                null,
                                "Échec de la vérification 2FA pour l'utilisateur: " + loginRequest.getUsername(),
                                request
                        );
                        return ResponseEntity.badRequest().body(
                                ApiResponse.error("Code 2FA invalide", "INVALID_2FA_CODE")
                        );
                    }
                } else {
                    // 2FA requis mais code non fourni
                    auditLogService.logAction(
                            loginRequest.getUsername(),
                            "2FA_REQUIRED",
                            "Auth",
                            null,
                            null,
                            "Code 2FA requis pour l'utilisateur: " + loginRequest.getUsername(),
                            request
                    );
                    return ResponseEntity.badRequest().body(
                            ApiResponse.error("Code 2FA requis", "2FA_REQUIRED")
                    );
                }
            }

            // Créer la réponse JWT
            JwtResponse jwtResponse = JwtResponse.builder()
                    .token(jwt)
                    .type("Bearer")
                    .id(userDetails.getId())
                    .username(userDetails.getUsername())
                    .email(userDetails.getEmail())
                    .roles(userDetails.getAuthorities().stream()
                            .map(grantedAuthority -> grantedAuthority.getAuthority())
                            .collect(Collectors.toList()))
                    .requires2fa(requires2fa)
                    .refreshToken(refreshToken)
                    .tokenExpiry(LocalDateTime.now().plusSeconds(jwtTokenProvider.getJwtExpirationInMs() / 1000))
                    .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshExpirationInMs() / 1000))
                    .twoFactorMethod(userDetails.getTwoFactorMethod())
                    .build();

            auditLogService.logAction(
                    loginRequest.getUsername(),
                    "SUCCESSFUL_LOGIN",
                    "Auth",
                    null,
                    null,
                    "Connexion réussie pour l'utilisateur: " + loginRequest.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Connexion réussie", jwtResponse));

        } catch (CustomAuthenticationException e) {
            auditLogService.logAction(
                    loginRequest.getUsername(),
                    "FAILED_LOGIN",
                    "Auth",
                    null,
                    null,
                    "Échec de la connexion: " + e.getMessage(),
                    request
            );
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(e.getMessage(), "AUTHENTICATION_FAILED")
            );
        } catch (DisabledException e) {
            auditLogService.logAction(
                    loginRequest.getUsername(),
                    "DISABLED_ACCOUNT_LOGIN",
                    "Auth",
                    null,
                    null,
                    "Tentative de connexion avec un compte désactivé: " + loginRequest.getUsername(),
                    request
            );
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Compte désactivé", "ACCOUNT_DISABLED")
            );
        } catch (LockedException e) {
            auditLogService.logAction(
                    loginRequest.getUsername(),
                    "LOCKED_ACCOUNT_LOGIN",
                    "Auth",
                    null,
                    null,
                    "Tentative de connexion avec un compte verrouillé: " + loginRequest.getUsername(),
                    request
            );
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Compte verrouillé", "ACCOUNT_LOCKED")
            );
        } catch (Exception e) {
            auditLogService.logAction(
                    loginRequest.getUsername(),
                    "LOGIN_ERROR",
                    "Auth",
                    null,
                    null,
                    "Erreur lors de la connexion: " + e.getMessage(),
                    request
            );
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Une erreur est survenue lors de la connexion", "INTERNAL_SERVER_ERROR")
            );
        }
    }

    @Operation(summary = "Rafraîchir le token JWT", description = "Rafraîchit le token JWT avec un refresh token valide")
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            String newToken = refreshTokenService.refreshToken(request.getRefreshToken());

            if (newToken == null) {
                return ResponseEntity.badRequest().body(
                        ApiResponse.error("Refresh token invalide ou expiré", "INVALID_REFRESH_TOKEN")
                );
            }

            // Récupérer les détails de l'utilisateur à partir du refresh token
            String username = jwtTokenProvider.getUsernameFromToken(request.getRefreshToken());
            CustomUserDetails userDetails = (CustomUserDetails) userService.loadUserByUsername(username);

            JwtResponse jwtResponse = JwtResponse.builder()
                    .token(newToken)
                    .type("Bearer")
                    .id(userDetails.getId())
                    .username(userDetails.getUsername())
                    .email(userDetails.getEmail())
                    .roles(userDetails.getAuthorities().stream()
                            .map(grantedAuthority -> grantedAuthority.getAuthority())
                            .collect(Collectors.toList()))
                    .requires2fa(userDetails.is2faEnabled())
                    .refreshToken(request.getRefreshToken()) // Réutiliser le même refresh token
                    .tokenExpiry(LocalDateTime.now().plusSeconds(jwtTokenProvider.getJwtExpirationInMs() / 1000))
                    .refreshTokenExpiry(jwtTokenProvider.getExpirationDateFromToken(request.getRefreshToken()).toLocalDateTime())
                    .twoFactorMethod(userDetails.getTwoFactorMethod())
                    .build();

            return ResponseEntity.ok(ApiResponse.success("Token rafraîchi avec succès", jwtResponse));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du rafraîchissement du token: " + e.getMessage(), "TOKEN_REFRESH_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnexion", description = "Déconnecte l'utilisateur et invalide le refresh token")
    @PostMapping("/signout")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> logout(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            refreshTokenService.deleteByUserId(userService.getUserByUsername(username).getId());

            auditLogService.logAction(
                    username,
                    "LOGOUT",
                    "Auth",
                    null,
                    null,
                    "Déconnexion de l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Déconnexion réussie", new MessageResponse("Déconnexion réussie")));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la déconnexion: " + e.getMessage(), "LOGOUT_FAILED")
            );
        }
    }

    @Operation(summary = "Activer le 2FA", description = "Active l'authentification à deux facteurs pour l'utilisateur connecté")
    @PostMapping("/2fa/enable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<TwoFactorResponse>> enable2FA(
            @Valid @RequestBody TwoFactorEnableRequest request,
            HttpServletRequest httpRequest) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            TwoFactorResponse response = twoFactorAuthService.enable2FA(username, request.getMethod());

            auditLogService.logAction(
                    username,
                    "ENABLE_2FA",
                    "Auth",
                    null,
                    null,
                    "2FA activé pour l'utilisateur: " + username + " avec la méthode: " + request.getMethod(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("2FA activé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation du 2FA: " + e.getMessage(), "2FA_ENABLE_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver le 2FA", description = "Désactive l'authentification à deux facteurs pour l'utilisateur connecté")
    @PostMapping("/2fa/disable")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> disable2FA(HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            twoFactorAuthService.disable2FA(username);

            auditLogService.logAction(
                    username,
                    "DISABLE_2FA",
                    "Auth",
                    null,
                    null,
                    "2FA désactivé pour l'utilisateur: " + username,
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
    @PostMapping("/2fa/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> verify2FACode(
            @Valid @RequestBody TwoFactorVerifyRequest request,
            HttpServletRequest httpRequest) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            boolean isValid = twoFactorAuthService.verify2FACode(
                    username,
                    request.getCode(),
                    request.getMethod()
            );

            if (isValid) {
                auditLogService.logAction(
                        username,
                        "VERIFY_2FA",
                        "Auth",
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
                        "Auth",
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

    @Operation(summary = "Authentification SSO", description = "Authentifie un utilisateur via un fournisseur SSO (Google, Microsoft, etc.)")
    @PostMapping("/sso")
    public ResponseEntity<ApiResponse<?>> ssoAuthenticate(
            @Valid @RequestBody SSORequest ssoRequest,
            HttpServletRequest request) {
        try {
            IntegrationResponse response = integrationService.authenticateWithSSO(
                    ssoRequest.getToken(),
                    ssoRequest.getProvider()
            );

            if (!response.isSuccess()) {
                auditLogService.logAction(
                        "SSO_USER",
                        "FAILED_SSO_LOGIN",
                        "Auth",
                        null,
                        null,
                        "Échec de l'authentification SSO avec " + ssoRequest.getProvider() + ": " + response.getMessage(),
                        request
                );
                return ResponseEntity.badRequest().body(
                        ApiResponse.error(response.getMessage(), "SSO_AUTH_FAILED")
                );
            }

            // Récupérer l'utilisateur depuis la réponse
            Map<String, Object> data = response.getData();
            Long userId = ((Number) data.get("userId")).longValue();
            User user = userService.getUserById(userId).orElseThrow();

            // Générer le token JWT
            String jwt = jwtTokenProvider.generateToken(user);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user);

            JwtResponse jwtResponse = JwtResponse.builder()
                    .token(jwt)
                    .type("Bearer")
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .roles(user.getRoles().stream()
                            .map(role -> role.getName())
                            .collect(Collectors.toList()))
                    .requires2fa(user.is2faEnabled())
                    .refreshToken(refreshToken)
                    .tokenExpiry(LocalDateTime.now().plusSeconds(jwtTokenProvider.getJwtExpirationInMs() / 1000))
                    .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshExpirationInMs() / 1000))
                    .twoFactorMethod(user.getTwoFactorMethod())
                    .build();

            auditLogService.logAction(
                    user.getUsername(),
                    "SUCCESSFUL_SSO_LOGIN",
                    "Auth",
                    null,
                    null,
                    "Connexion SSO réussie via " + ssoRequest.getProvider() + " pour l'utilisateur: " + user.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Connexion SSO réussie", jwtResponse));

        } catch (Exception e) {
            auditLogService.logAction(
                    "SSO_USER",
                    "SSO_LOGIN_ERROR",
                    "Auth",
                    null,
                    null,
                    "Erreur lors de l'authentification SSO: " + e.getMessage(),
                    request
            );
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de l'authentification SSO: " + e.getMessage(), "INTERNAL_SERVER_ERROR")
            );
        }
    }

    @Operation(summary = "Réinitialisation du mot de passe - Demande", description = "Initie la procédure de réinitialisation du mot de passe")
    @PostMapping("/password/reset-request")
    public ResponseEntity<ApiResponse<MessageResponse>> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequestRequest request,
            HttpServletRequest httpRequest) {
        try {
            userService.requestPasswordReset(request.getEmail());

            auditLogService.logAction(
                    "SYSTEM",
                    "PASSWORD_RESET_REQUEST",
                    "Auth",
                    null,
                    null,
                    "Demande de réinitialisation de mot de passe pour: " + request.getEmail(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Si l'email existe dans notre système, un lien de réinitialisation a été envoyé.",
                    new MessageResponse("Si l'email existe dans notre système, un lien de réinitialisation a été envoyé.")
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la demande de réinitialisation: " + e.getMessage(), "PASSWORD_RESET_REQUEST_FAILED")
            );
        }
    }

    @Operation(summary = "Réinitialisation du mot de passe - Validation", description = "Réinitialise le mot de passe avec un token valide")
    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<MessageResponse>> resetPassword(
            @Valid @RequestBody PasswordResetRequest passwordResetRequest,
            HttpServletRequest request) {
        try {
            if (!passwordResetRequest.getNewPassword().equals(passwordResetRequest.getConfirmPassword())) {
                return ResponseEntity.badRequest().body(
                        ApiResponse.error("Les mots de passe ne correspondent pas", "PASSWORD_MISMATCH")
                );
            }

            userService.resetPassword(passwordResetRequest.getToken(), passwordResetRequest.getNewPassword());

            auditLogService.logAction(
                    "SYSTEM",
                    "PASSWORD_RESET",
                    "Auth",
                    null,
                    null,
                    "Réinitialisation du mot de passe avec le token: " + passwordResetRequest.getToken(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Mot de passe réinitialisé avec succès",
                    new MessageResponse("Mot de passe réinitialisé avec succès")
            ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Token de réinitialisation invalide ou expiré", "INVALID_RESET_TOKEN")
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la réinitialisation du mot de passe: " + e.getMessage(), "PASSWORD_RESET_FAILED")
            );
        }
    }

    @Operation(summary = "Changement du mot de passe", description = "Change le mot de passe de l'utilisateur connecté")
    @PostMapping("/password/change")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<MessageResponse>> changePassword(
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest,
            HttpServletRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            userService.changePassword(username, changePasswordRequest.getCurrentPassword(), changePasswordRequest.getNewPassword());

            auditLogService.logAction(
                    username,
                    "PASSWORD_CHANGE",
                    "Auth",
                    null,
                    null,
                    "Changement de mot de passe pour l'utilisateur: " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Mot de passe changé avec succès",
                    new MessageResponse("Mot de passe changé avec succès")
            ));
        } catch (SIRHException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(e.getMessage(), "PASSWORD_CHANGE_FAILED")
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du changement de mot de passe: " + e.getMessage(), "INTERNAL_SERVER_ERROR")
            );
        }
    }
}