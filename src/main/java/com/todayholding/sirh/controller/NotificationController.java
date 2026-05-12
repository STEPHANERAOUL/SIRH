package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.NotificationRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.NotificationResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Endpoints pour la gestion des notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer une notification", description = "Crée une nouvelle notification")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(
            @Valid @RequestBody NotificationRequest notificationRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            NotificationResponse response = notificationService.createNotification(notificationRequest, username);

            auditLogService.logAction(
                    username,
                    "CREATE_NOTIFICATION",
                    "Notification",
                    response.getId(),
                    null,
                    "Notification créée: " + response.getMessage(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Notification créée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de la notification: " + e.getMessage(), "NOTIFICATION_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les notifications", description = "Récupère la liste de toutes les notifications avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getAllNotifications(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<NotificationResponse> notifications = notificationService.getAllNotifications(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_NOTIFICATIONS",
                    "Notification",
                    null,
                    null,
                    "Liste des notifications récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des notifications récupérée avec succès", notifications));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des notifications: " + e.getMessage(), "NOTIFICATION_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les notifications de l'utilisateur connecté", description = "Récupère les notifications pour l'utilisateur actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestParam(required = false, defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<NotificationResponse> notifications = notificationService.getNotificationsByUser(username, unreadOnly, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_NOTIFICATIONS",
                    "Notification",
                    null,
                    null,
                    "Liste des notifications de l'utilisateur connecté récupérée (non lues seulement: " + unreadOnly + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos notifications récupérées avec succès", notifications));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos notifications: " + e.getMessage(), "MY_NOTIFICATIONS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une notification par ID", description = "Récupère les détails d'une notification spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<NotificationResponse>> getNotificationById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return notificationService.getNotificationById(id)
                    .map(notification -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_NOTIFICATION",
                                "Notification",
                                notification.getId(),
                                null,
                                "Notification consultée: " + notification.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Notification trouvée", notification));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la notification: " + e.getMessage(), "NOTIFICATION_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Marquer une notification comme lue", description = "Marque une notification comme lue")
    @PostMapping("/{id}/read")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<NotificationResponse>> markNotificationAsRead(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            NotificationResponse response = notificationService.markNotificationAsRead(id, username);

            auditLogService.logAction(
                    username,
                    "MARK_NOTIFICATION_AS_READ",
                    "Notification",
                    response.getId(),
                    null,
                    "Notification marquée comme lue: " + response.getId(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Notification marquée comme lue avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du marquage de la notification comme lue: " + e.getMessage(), "MARK_NOTIFICATION_READ_FAILED")
            );
        }
    }

    @Operation(summary = "Marquer toutes les notifications comme lues", description = "Marque toutes les notifications de l'utilisateur connecté comme lues")
    @PostMapping("/me/read-all")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> markAllNotificationsAsRead(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            notificationService.markAllNotificationsAsRead(username);

            auditLogService.logAction(
                    username,
                    "MARK_ALL_NOTIFICATIONS_AS_READ",
                    "Notification",
                    null,
                    null,
                    "Toutes les notifications marquées comme lues pour l'utilisateur connecté",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Toutes les notifications marquées comme lues avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du marquage de toutes les notifications comme lues: " + e.getMessage(), "MARK_ALL_NOTIFICATIONS_READ_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer une notification", description = "Supprime une notification")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable Long id, HttpServletRequest request) {
        try {
            notificationService.deleteNotification(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_NOTIFICATION",
                    "Notification",
                    id,
                    null,
                    "Notification supprimée avec l'ID: " + id,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Notification supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de la notification: " + e.getMessage(), "NOTIFICATION_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le nombre de notifications non lues", description = "Récupère le nombre de notifications non lues pour l'utilisateur connecté")
    @GetMapping("/me/unread-count")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Long>> getUnreadNotificationCount(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            long count = notificationService.getUnreadNotificationCount(username);

            auditLogService.logAction(
                    username,
                    "VIEW_UNREAD_NOTIFICATION_COUNT",
                    "Notification",
                    null,
                    null,
                    "Nombre de notifications non lues récupéré: " + count,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Nombre de notifications non lues récupéré avec succès", count));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du nombre de notifications non lues: " + e.getMessage(), "UNREAD_NOTIFICATION_COUNT_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des notifications", description = "Recherche des notifications par message ou métadonnées")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> searchNotifications(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<NotificationResponse> notifications = notificationService.searchNotifications(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_NOTIFICATIONS",
                    "Notification",
                    null,
                    null,
                    "Recherche de notifications avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", notifications));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de notifications: " + e.getMessage(), "NOTIFICATION_SEARCH_FAILED")
            );
        }
    }
}