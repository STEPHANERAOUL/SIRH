package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.WebSocketSessionService;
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
@RequestMapping("/api/ws-sessions")
@Tag(name = "Sessions WebSocket", description = "Endpoints pour la gestion des sessions WebSocket")
public class WebSocketSessionController {

    @Autowired
    private WebSocketSessionService webSocketSessionService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Lister toutes les sessions WebSocket actives", description = "Récupère la liste de toutes les sessions WebSocket actives")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllActiveWebSocketSessions(HttpServletRequest request) {
        try {
            List<Map<String, Object>> sessions = webSocketSessionService.getAllActiveSessions();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_WS_SESSIONS",
                    "WebSocketSession",
                    null,
                    null,
                    "Liste des sessions WebSocket actives récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des sessions WebSocket actives récupérée avec succès", sessions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des sessions WebSocket: " + e.getMessage(), "WS_SESSIONS_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les sessions WebSocket de l'utilisateur connecté", description = "Récupère les sessions WebSocket actives de l'utilisateur actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyWebSocketSessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<Map<String, Object>> sessions = webSocketSessionService.getSessionsByUser(username);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_WS_SESSIONS",
                    "WebSocketSession",
                    null,
                    null,
                    "Liste des sessions WebSocket de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos sessions WebSocket récupérées avec succès", sessions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos sessions WebSocket: " + e.getMessage(), "MY_WS_SESSIONS_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter une session WebSocket spécifique", description = "Déconnecte une session WebSocket spécifique par son ID")
    @PostMapping("/{sessionId}/disconnect")
    @PreAuthorize("hasRole('SUPER_ADMIN') or #username == authentication.name")
    public ResponseEntity<ApiResponse<Void>> disconnectWebSocketSession(
            @PathVariable String sessionId,
            @RequestParam String username,
            HttpServletRequest request) {
        try {
            webSocketSessionService.disconnectSession(sessionId, username);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DISCONNECT_WS_SESSION",
                    "WebSocketSession",
                    null,
                    null,
                    "Session WebSocket " + sessionId + " de l'utilisateur " + username + " déconnectée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Session WebSocket déconnectée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion de la session WebSocket: " + e.getMessage(), "WS_SESSION_DISCONNECT_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter toutes les sessions WebSocket de l'utilisateur connecté", description = "Déconnecte toutes les sessions WebSocket de l'utilisateur sauf la session actuelle")
    @PostMapping("/me/disconnect-others")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> disconnectOtherWebSocketSessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            String currentSessionId = request.getSession().getId();
            webSocketSessionService.disconnectOtherSessions(username, currentSessionId);

            auditLogService.logAction(
                    username,
                    "DISCONNECT_OTHER_WS_SESSIONS",
                    "WebSocketSession",
                    null,
                    null,
                    "Toutes les sessions WebSocket sauf la session actuelle déconnectées pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Toutes les autres sessions WebSocket déconnectées avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion des autres sessions WebSocket: " + e.getMessage(), "OTHER_WS_SESSIONS_DISCONNECT_FAILED")
            );
        }
    }

    @Operation(summary = "Déconnecter toutes les sessions WebSocket de l'utilisateur connecté", description = "Déconnecte toutes les sessions WebSocket de l'utilisateur")
    @PostMapping("/me/disconnect-all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> disconnectAllWebSocketSessions(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            webSocketSessionService.disconnectAllSessions(username);

            auditLogService.logAction(
                    username,
                    "DISCONNECT_ALL_WS_SESSIONS",
                    "WebSocketSession",
                    null,
                    null,
                    "Toutes les sessions WebSocket déconnectées pour l'utilisateur " + username,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Toutes les sessions WebSocket déconnectées avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la déconnexion de toutes les sessions WebSocket: " + e.getMessage(), "ALL_WS_SESSIONS_DISCONNECT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le nombre de sessions WebSocket actives", description = "Récupère le nombre de sessions WebSocket actives dans le système")
    @GetMapping("/count")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Long>> getWebSocketSessionCount(HttpServletRequest request) {
        try {
            long count = webSocketSessionService.getActiveSessionCount();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_WS_SESSION_COUNT",
                    "WebSocketSession",
                    null,
                    null,
                    "Nombre de sessions WebSocket actives récupéré: " + count,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Nombre de sessions WebSocket actives récupéré avec succès", count));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du nombre de sessions WebSocket: " + e.getMessage(), "WS_SESSION_COUNT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des sessions WebSocket", description = "Récupère les statistiques sur les sessions WebSocket (par utilisateur, durée, etc.)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWebSocketSessionStats(HttpServletRequest request) {
        try {
            Map<String, Object> stats = webSocketSessionService.getSessionStats();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_WS_SESSION_STATS",
                    "WebSocketSession",
                    null,
                    null,
                    "Statistiques des sessions WebSocket récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des sessions WebSocket récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des sessions WebSocket: " + e.getMessage(), "WS_SESSION_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Envoyer un message de test à une session WebSocket", description = "Envoie un message de test à une session WebSocket spécifique pour vérifier la connectivité")
    @PostMapping("/{sessionId}/test")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> sendTestMessageToSession(
            @PathVariable String sessionId,
            @RequestParam String message,
            HttpServletRequest request) {
        try {
            webSocketSessionService.sendTestMessageToSession(sessionId, message);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEND_WS_TEST_MESSAGE",
                    "WebSocketSession",
                    null,
                    null,
                    "Message de test envoyé à la session WebSocket " + sessionId + ": " + message,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Message de test envoyé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi du message de test: " + e.getMessage(), "WS_TEST_MESSAGE_FAILED")
            );
        }
    }
}
