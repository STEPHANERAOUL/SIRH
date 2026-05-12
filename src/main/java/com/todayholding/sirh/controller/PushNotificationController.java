package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.PushNotificationRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.PushNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/push-notifications")
@Tag(name = "Notifications Push", description = "Endpoints pour la gestion des notifications push mobiles")
public class PushNotificationController {

    @Autowired
    private PushNotificationService pushNotificationService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Envoyer une notification push à un utilisateur", description = "Envoie une notification push à un utilisateur spécifique")
    @PostMapping("/send")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendPushNotificationToUser(
            @Valid @RequestBody PushNotificationRequest request,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = pushNotificationService.sendPushNotificationToUser(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SEND_PUSH_NOTIFICATION_TO_USER",
                    "PushNotification",
                    null,
                    null,
                    "Notification push envoyée à l'utilisateur " + request.getUserId() +
                            ": " + request.getTitle(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Notification push envoyée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi de la notification push: " + e.getMessage(), "PUSH_NOTIFICATION_SEND_FAILED")
            );
        }
    }

    @Operation(summary = "Envoyer une notification push à un groupe d'utilisateurs", description = "Envoie une notification push à un groupe d'utilisateurs (ex: un département)")
    @PostMapping("/send/group")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendPushNotificationToGroup(
            @Valid @RequestBody PushNotificationRequest request,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = pushNotificationService.sendPushNotificationToGroup(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SEND_PUSH_NOTIFICATION_TO_GROUP",
                    "PushNotification",
                    null,
                    null,
                    "Notification push envoyée au groupe " + request.getGroupId() +
                            ": " + request.getTitle(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Notification push envoyée au groupe avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi de la notification push au groupe: " + e.getMessage(), "PUSH_NOTIFICATION_GROUP_SEND_FAILED")
            );
        }
    }

    @Operation(summary = "Envoyer une notification push à tous les utilisateurs", description = "Envoie une notification push à tous les utilisateurs")
    @PostMapping("/send/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendPushNotificationToAll(
            @Valid @RequestBody PushNotificationRequest request,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = pushNotificationService.sendPushNotificationToAll(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SEND_PUSH_NOTIFICATION_TO_ALL",
                    "PushNotification",
                    null,
                    null,
                    "Notification push envoyée à tous les utilisateurs: " + request.getTitle(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Notification push envoyée à tous les utilisateurs avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi de la notification push à tous les utilisateurs: " + e.getMessage(), "PUSH_NOTIFICATION_ALL_SEND_FAILED")
            );
        }
    }

    @Operation(summary = "Enregistrer un token de device pour les notifications push", description = "Enregistre un token de device (FCM, APNS) pour un utilisateur")
    @PostMapping("/register-device")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerDeviceToken(
            @RequestParam String token,
            @RequestParam String platform,
            @RequestParam(required = false, defaultValue = "FCM") String type,
            HttpServletRequest httpRequest) {
        try {
            String username = httpRequest.getUserPrincipal().getName();
            Map<String, Object> result = pushNotificationService.registerDeviceToken(username, token, platform, type);

            auditLogService.logAction(
                    username,
                    "REGISTER_DEVICE_TOKEN",
                    "PushNotification",
                    null,
                    null,
                    "Token de device enregistré pour l'utilisateur: plateforme=" + platform +
                            ", type=" + type,
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Token de device enregistré avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'enregistrement du token de device: " + e.getMessage(), "DEVICE_TOKEN_REGISTRATION_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un token de device", description = "Supprime un token de device pour un utilisateur")
    @DeleteMapping("/unregister-device")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> unregisterDeviceToken(
            @RequestParam String token,
            HttpServletRequest httpRequest) {
        try {
            String username = httpRequest.getUserPrincipal().getName();
            pushNotificationService.unregisterDeviceToken(username, token);

            auditLogService.logAction(
                    username,
                    "UNREGISTER_DEVICE_TOKEN",
                    "PushNotification",
                    null,
                    null,
                    "Token de device supprimé pour l'utilisateur",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Token de device supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du token de device: " + e.getMessage(), "DEVICE_TOKEN_UNREGISTRATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister les tokens de device d'un utilisateur", description = "Récupère la liste des tokens de device enregistrés pour un utilisateur")
    @GetMapping("/devices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserDeviceTokens(
            @RequestParam(required = false) Long userId,
            HttpServletRequest httpRequest) {
        try {
            String username = userId != null ?
                    pushNotificationService.getUsernameById(userId) :
                    httpRequest.getUserPrincipal().getName();
            List<Map<String, Object>> devices = pushNotificationService.getUserDeviceTokens(username);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_USER_DEVICE_TOKENS",
                    "PushNotification",
                    null,
                    null,
                    "Liste des tokens de device de l'utilisateur " + username + " récupérée",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Tokens de device de l'utilisateur récupérés avec succès",
                    devices
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des tokens de device: " + e.getMessage(), "DEVICE_TOKENS_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des notifications push", description = "Récupère les statistiques sur les notifications push envoyées")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPushNotificationStats(
            @RequestParam(required = false) String period,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> stats = pushNotificationService.getPushNotificationStats(period);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_PUSH_NOTIFICATION_STATS",
                    "PushNotification",
                    null,
                    null,
                    "Statistiques des notifications push récupérées pour la période: " + period,
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Statistiques des notifications push récupérées avec succès",
                    stats
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des notifications push: " + e.getMessage(), "PUSH_NOTIFICATION_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Tester une notification push", description = "Envoie une notification push de test à un utilisateur")
    @PostMapping("/test")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testPushNotification(
            @RequestParam(required = false) Long userId,
            HttpServletRequest httpRequest) {
        try {
            String username = userId != null ?
                    pushNotificationService.getUsernameById(userId) :
                    httpRequest.getUserPrincipal().getName();
            Map<String, Object> result = pushNotificationService.testPushNotification(username);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "TEST_PUSH_NOTIFICATION",
                    "PushNotification",
                    null,
                    null,
                    "Notification push de test envoyée à l'utilisateur " + username,
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Notification push de test envoyée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'envoi de la notification push de test: " + e.getMessage(), "PUSH_NOTIFICATION_TEST_FAILED")
            );
        }
    }
}