package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.SessionService;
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
@RequestMapping("/api/sessions")
@Tag(name = "Sessions", description = "Endpoints pour la gestion des sessions utilisateur")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Lister toutes les sessions actives", description = "Récupère la liste de toutes les sessions utilisateur actives")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllActiveSessions(HttpServletRequest request) {
        try {
            List<Map<String, Object>> sessions = sessionService.getAllActiveSessions();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_ACTIVE_SESSIONS",
                    "Session",
                    null,
                    null,
                    "Liste des sessions actives récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des sessions actives récupérée avec succès", sessions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des sessions actives: " + e.getMessage(), "ACTIVE_SESSIONS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les sessions de l'utilisateur connecté", description = "Récupère les sessions actives de l'utilisateur actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMySessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<Map<String, Object>> sessions = sessionService.getSessionsByUser(username);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_SESSIONS",
                    "Session",
                    null,
                    null,
                    "Liste des sessions de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos sessions récupérées avec succès", sessions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos sessions: " + e.getMessage(), "MY_SESSIONS_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter une session spécifique", description = "Déconnecte une session spécifique par son ID")
    @PostMapping("/{sessionId}/logout")
    @PreAuthorize("hasRole('SUPER_ADMIN') or #username == authentication.name")
    public ResponseEntity<ApiResponse<Void>> logoutSession(
            @PathVariable String sessionId,
            @RequestParam String username,
            HttpServletRequest request) {
        try {
            sessionService.logoutSession(sessionId, username);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LOGOUT_SESSION",
                    "Session",
                    null,
                    null,
                    "Session " + sessionId + " de l'utilisateur " + username + " déconnectée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Session déconnectée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion de la session: " + e.getMessage(), "SESSION_LOGOUT_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter toutes les sessions sauf la actuelle", description = "Déconnecte toutes les sessions de l'utilisateur sauf la session actuelle")
    @PostMapping("/me/logout-others")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> logoutOtherSessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            String currentSessionId = request.getSession().getId();
            sessionService.logoutOtherSessions(username, currentSessionId);

            auditLogService.logAction(
                    username,
                    "LOGOUT_OTHER_SESSIONS",
                    "Session",
                    null,
                    null,
                    "Toutes les sessions sauf la session actuelle déconnectées pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Toutes les autres sessions déconnectées avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion des autres sessions: " + e.getMessage(), "OTHER_SESSIONS_LOGOUT_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter toutes les sessions", description = "Déconnecte toutes les sessions de l'utilisateur")
    @PostMapping("/me/logout-all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> logoutAllSessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            sessionService.logoutAllSessions(username);

            auditLogService.logAction(
                    username,
                    "LOGOUT_ALL_SESSIONS",
                    "Session",
                    null,
                    null,
                    "Toutes les sessions déconnectées pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Toutes les sessions déconnectées avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion de toutes les sessions: " + e.getMessage(), "ALL_SESSIONS_LOGOUT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le nombre de sessions actives", description = "Récupère le nombre de sessions actives dans le système")
    @GetMapping("/count")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Long>> getActiveSessionCount(HttpServletRequest request) {
        try {
            long count = sessionService.getActiveSessionCount();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_ACTIVE_SESSION_COUNT",
                    "Session",
                    null,
                    null,
                    "Nombre de sessions actives récupéré: " + count,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Nombre de sessions actives récupéré avec succès", count));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du nombre de sessions actives: " + e.getMessage(), "SESSION_COUNT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des sessions", description = "Récupère les statistiques sur les sessions (par utilisateur, durée, etc.)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSessionStats(HttpServletRequest request) {
        try {
            Map<String, Object> stats = sessionService.getSessionStats();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SESSION_STATS",
                    "Session",
                    null,
                    null,
                    "Statistiques des sessions récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des sessions récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des sessions: " + e.getMessage(), "SESSION_STATS_FAILED")
            );
        }
    }
}
