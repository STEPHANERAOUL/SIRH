package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.NotificationTemplateRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.NotificationTemplateResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.NotificationTemplateService;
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
@RequestMapping("/api/notification-templates")
@Tag(name = "Templates de Notification", description = "Endpoints pour la gestion des templates de notification")
public class NotificationTemplateController {

    @Autowired
    private NotificationTemplateService notificationTemplateService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un template de notification", description = "Crée un nouveau template pour les notifications (email, SMS, in-app)")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> createNotificationTemplate(
            @Valid @RequestBody NotificationTemplateRequest templateRequest,
            HttpServletRequest request) {
        try {
            NotificationTemplateResponse response = notificationTemplateService.createNotificationTemplate(templateRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_NOTIFICATION_TEMPLATE",
                    "NotificationTemplate",
                    response.getId(),
                    null,
                    "Template de notification créé: " + response.getName() + " (type: " + response.getEventType() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Template de notification créé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création du template: " + e.getMessage(), "TEMPLATE_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les templates de notification", description = "Récupère la liste de tous les templates de notification avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<NotificationTemplateResponse>>> getAllNotificationTemplates(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<NotificationTemplateResponse> templates = notificationTemplateService.getAllNotificationTemplates(
                    eventType, channel, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_NOTIFICATION_TEMPLATES",
                    "NotificationTemplate",
                    null,
                    null,
                    "Liste des templates de notification récupérée (type: " + eventType + ", canal: " + channel + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des templates récupérée avec succès", templates));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des templates: " + e.getMessage(), "TEMPLATE_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un template de notification par ID", description = "Récupère les détails d'un template de notification spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> getNotificationTemplateById(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            return notificationTemplateService.getNotificationTemplateById(id)
                    .map(template -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_NOTIFICATION_TEMPLATE",
                                "NotificationTemplate",
                                template.getId(),
                                null,
                                "Template de notification consulté: " + template.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Template trouvé", template));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du template: " + e.getMessage(), "TEMPLATE_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un template par type d'événement", description = "Récupère un template de notification par type d'événement")
    @GetMapping("/event/{eventType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> getNotificationTemplateByEventType(
            @PathVariable String eventType,
            @RequestParam(required = false) String channel,
            HttpServletRequest request) {
        try {
            return notificationTemplateService.getNotificationTemplateByEventTypeAndChannel(eventType, channel)
                    .map(template -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_NOTIFICATION_TEMPLATE_BY_EVENT",
                                "NotificationTemplate",
                                template.getId(),
                                null,
                                "Template pour l'événement " + eventType + " et canal " + channel + " récupéré",
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Template trouvé", template));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du template: " + e.getMessage(), "TEMPLATE_BY_EVENT_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un template de notification", description = "Met à jour un template de notification existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> updateNotificationTemplate(
            @PathVariable Long id,
            @Valid @RequestBody NotificationTemplateRequest templateRequest,
            HttpServletRequest request) {
        try {
            NotificationTemplateResponse response = notificationTemplateService.updateNotificationTemplate(id, templateRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_NOTIFICATION_TEMPLATE",
                    "NotificationTemplate",
                    response.getId(),
                    null,
                    "Template de notification mis à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Template mis à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour du template: " + e.getMessage(), "TEMPLATE_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un template de notification", description = "Supprime un template de notification")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteNotificationTemplate(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            NotificationTemplateResponse template = notificationTemplateService.getNotificationTemplateById(id)
                    .orElseThrow(() -> new RuntimeException("Template non trouvé"));

            notificationTemplateService.deleteNotificationTemplate(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_NOTIFICATION_TEMPLATE",
                    "NotificationTemplate",
                    id,
                    null,
                    "Template de notification supprimé: " + template.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Template supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du template: " + e.getMessage(), "TEMPLATE_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Activer un template de notification", description = "Active un template de notification désactivé")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> activateNotificationTemplate(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            NotificationTemplateResponse response = notificationTemplateService.activateNotificationTemplate(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ACTIVATE_NOTIFICATION_TEMPLATE",
                    "NotificationTemplate",
                    response.getId(),
                    null,
                    "Template de notification activé: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Template activé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation du template: " + e.getMessage(), "TEMPLATE_ACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver un template de notification", description = "Désactive un template de notification")
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> deactivateNotificationTemplate(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            NotificationTemplateResponse response = notificationTemplateService.deactivateNotificationTemplate(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DEACTIVATE_NOTIFICATION_TEMPLATE",
                    "NotificationTemplate",
                    response.getId(),
                    null,
                    "Template de notification désactivé: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Template désactivé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la désactivation du template: " + e.getMessage(), "TEMPLATE_DEACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les templates actifs", description = "Récupère la liste des templates de notification actifs")
    @GetMapping("/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<NotificationTemplateResponse>>> getActiveNotificationTemplates(
            HttpServletRequest request) {
        try {
            List<NotificationTemplateResponse> templates = notificationTemplateService.getActiveNotificationTemplates();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_ACTIVE_NOTIFICATION_TEMPLATES",
                    "NotificationTemplate",
                    null,
                    null,
                    "Liste des templates actifs récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Templates actifs récupérés avec succès", templates));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des templates actifs: " + e.getMessage(), "ACTIVE_TEMPLATES_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des templates de notification", description = "Recherche des templates par nom ou type d'événement")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<NotificationTemplateResponse>>> searchNotificationTemplates(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<NotificationTemplateResponse> templates = notificationTemplateService.searchNotificationTemplates(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_NOTIFICATION_TEMPLATES",
                    "NotificationTemplate",
                    null,
                    null,
                    "Recherche de templates avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", templates));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de templates: " + e.getMessage(), "TEMPLATE_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les types d'événements disponibles", description = "Récupère la liste des types d'événements disponibles pour les templates")
    @GetMapping("/event-types")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH')")
    public ResponseEntity<ApiResponse<List<String>>> getEventTypes(HttpServletRequest request) {
        try {
            List<String> eventTypes = notificationTemplateService.getEventTypes();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EVENT_TYPES",
                    "NotificationTemplate",
                    null,
                    null,
                    "Liste des types d'événements récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Types d'événements récupérés avec succès", eventTypes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des types d'événements: " + e.getMessage(), "EVENT_TYPES_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les canaux disponibles", description = "Récupère la liste des canaux disponibles pour les notifications")
    @GetMapping("/channels")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH')")
    public ResponseEntity<ApiResponse<List<String>>> getChannels(HttpServletRequest request) {
        try {
            List<String> channels = notificationTemplateService.getChannels();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CHANNELS",
                    "NotificationTemplate",
                    null,
                    null,
                    "Liste des canaux de notification récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Canaux de notification récupérés avec succès", channels));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des canaux: " + e.getMessage(), "CHANNELS_FAILED")
            );
        }
    }
}