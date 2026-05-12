package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/refresh-tokens")
@Tag(name = "Refresh Tokens", description = "Endpoints pour la gestion des refresh tokens JWT")
public class RefreshTokenController {

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Lister tous les refresh tokens", description = "Récupère la liste de tous les refresh tokens actifs")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllRefreshTokens(HttpServletRequest request) {
        try {
            List<Map<String, Object>> tokens = refreshTokenService.getAllRefreshTokens();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_REFRESH_TOKENS",
                    "RefreshToken",
                    null,
                    null,
                    "Liste des refresh tokens récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des refresh tokens récupérée avec succès", tokens));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des refresh tokens: " + e.getMessage(), "REFRESH_TOKENS_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les refresh tokens de l'utilisateur connecté", description = "Récupère les refresh tokens de l'utilisateur actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyRefreshTokens(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<Map<String, Object>> tokens = refreshTokenService.getRefreshTokensByUser(username);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_REFRESH_TOKENS",
                    "RefreshToken",
                    null,
                    null,
                    "Liste des refresh tokens de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos refresh tokens récupérés avec succès", tokens));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos refresh tokens: " + e.getMessage(), "MY_REFRESH_TOKENS_FAILED")
            );
        }
    }

    @Operation(summary = "Révoquer un refresh token", description = "Révoque un refresh token spécifique")
    @PostMapping("/{token}/revoke")
    @PreAuthorize("hasRole('SUPER_ADMIN') or #username == authentication.name")
    public ResponseEntity<ApiResponse<Void>> revokeRefreshToken(
            @PathVariable String token,
            @RequestParam String username,
            HttpServletRequest request) {
        try {
            refreshTokenService.revokeRefreshToken(token, username);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "REVOKE_REFRESH_TOKEN",
                    "RefreshToken",
                    null,
                    null,
                    "Refresh token révoqué pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Refresh token révoqué avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la révocation du refresh token: " + e.getMessage(), "REFRESH_TOKEN_REVOKED_FAILED")
            );
        }
    }

    @Operation(summary = "Révoquer tous les refresh tokens de l'utilisateur connecté", description = "Révoque tous les refresh tokens de l'utilisateur actuellement connecté")
    @PostMapping("/me/revoke-all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> revokeAllRefreshTokens(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            refreshTokenService.revokeAllRefreshTokens(username);

            auditLogService.logAction(
                    username,
                    "REVOKE_ALL_REFRESH_TOKENS",
                    "RefreshToken",
                    null,
                    null,
                    "Tous les refresh tokens révoqués pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tous les refresh tokens révoqués avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la révocation de tous les refresh tokens: " + e.getMessage(), "ALL_REFRESH_TOKENS_REVOKED_FAILED")
            );
        }
    }

    @Operation(summary = "Révoquer tous les refresh tokens", description = "Révoque tous les refresh tokens du système")
    @PostMapping("/revoke-all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> revokeAllRefreshTokensGlobally(HttpServletRequest request) {
        try {
            refreshTokenService.revokeAllRefreshTokens();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "REVOKE_ALL_REFRESH_TOKENS_GLOBALLY",
                    "RefreshToken",
                    null,
                    null,
                    "Tous les refresh tokens du système révoqués",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tous les refresh tokens du système révoqués avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la révocation de tous les refresh tokens: " + e.getMessage(), "ALL_REFRESH_TOKENS_GLOBAL_REVOKED_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le nombre de refresh tokens actifs", description = "Récupère le nombre de refresh tokens actifs dans le système")
    @GetMapping("/count")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Long>> getRefreshTokenCount(HttpServletRequest request) {
        try {
            long count = refreshTokenService.getRefreshTokenCount();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_REFRESH_TOKEN_COUNT",
                    "RefreshToken",
                    null,
                    null,
                    "Nombre de refresh tokens actifs récupéré: " + count,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Nombre de refresh tokens actifs récupéré avec succès", count));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du nombre de refresh tokens: " + e.getMessage(), "REFRESH_TOKEN_COUNT_FAILED")
            );
        }
    }
}