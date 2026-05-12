package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.IntegrationRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.IntegrationResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.IntegrationService;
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
@RequestMapping("/api/integrations")
@Tag(name = "Intégrations", description = "Endpoints pour la gestion des intégrations externes (ERP, SSO, etc.)")
public class IntegrationController {
    @Autowired
    private IntegrationService integrationService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Synchroniser avec un ERP", description = "Synchronise les données avec un système ERP externe")
    @PostMapping("/erp/sync")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<IntegrationResponse>> syncWithERP(
            @Valid @RequestBody IntegrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            IntegrationResponse response = integrationService.syncWithERP(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "ERP_SYNC",
                    "Integration",
                    null,
                    null,
                    "Synchronisation avec l'ERP " + request.getProvider() +
                            " pour l'entité " + request.getEntityType() +
                            (request.getEntityId() != null ? " (ID: " + request.getEntityId() + ")" : ""),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Synchronisation ERP effectuée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la synchronisation avec l'ERP: " + e.getMessage(), "ERP_SYNC_FAILED")
            );
        }
    }

    @Operation(summary = "Authentifier avec un fournisseur SSO", description = "Authentifie un utilisateur via un fournisseur SSO (Google, Microsoft, etc.)")
    @PostMapping("/sso/authenticate")
    public ResponseEntity<ApiResponse<IntegrationResponse>> authenticateWithSSO(
            @Valid @RequestBody IntegrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            IntegrationResponse response = integrationService.authenticateWithSSO(request.getToken(), request.getProvider());

            if (!response.isSuccess()) {
                return ResponseEntity.badRequest().body(
                        ApiResponse.error(response.getMessage(), "SSO_AUTH_FAILED")
                );
            }

            auditLogService.logAction(
                    "SSO_USER",
                    "SSO_AUTHENTICATION",
                    "Integration",
                    null,
                    null,
                    "Authentification SSO avec " + request.getProvider() + " réussie",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Authentification SSO réussie", response));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de l'authentification SSO: " + e.getMessage(), "SSO_AUTH_ERROR")
            );
        }
    }

    @Operation(summary = "Importer des données depuis un fichier", description = "Importe des données (employés, contrats, etc.) depuis un fichier externe")
    @PostMapping("/import")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<IntegrationResponse>> importData(
            @RequestParam String entityType,
            @RequestParam(required = false) Long entityId,
            @Valid @RequestBody IntegrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            IntegrationResponse response = integrationService.importData(entityType, entityId, request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "DATA_IMPORT",
                    "Integration",
                    null,
                    null,
                    "Import de données de type " + entityType +
                            (entityId != null ? " pour l'ID " + entityId : "") +
                            " depuis " + request.getProvider(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Données importées avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'import des données: " + e.getMessage(), "DATA_IMPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Exporter des données vers un fichier", description = "Exporte des données (employés, paies, etc.) vers un fichier externe")
    @PostMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<IntegrationResponse>> exportData(
            @RequestParam String entityType,
            @RequestParam(required = false) List<Long> entityIds,
            @Valid @RequestBody IntegrationRequest request,
            HttpServletRequest httpRequest) {
        try {
            IntegrationResponse response = integrationService.exportData(entityType, entityIds, request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "DATA_EXPORT",
                    "Integration",
                    null,
                    null,
                    "Export de données de type " + entityType +
                            (entityIds != null && !entityIds.isEmpty() ? " pour les IDs " + entityIds : "") +
                            " vers " + request.getProvider(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Données exportées avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'export des données: " + e.getMessage(), "DATA_EXPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la connectivité avec un service externe", description = "Vérifie la connectivité avec un service externe (ERP, SSO, etc.)")
    @GetMapping("/{provider}/check")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<IntegrationResponse>> checkIntegration(
            @PathVariable String provider,
            HttpServletRequest httpRequest) {
        try {
            IntegrationResponse response = integrationService.checkIntegration(provider);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "CHECK_INTEGRATION",
                    "Integration",
                    null,
                    null,
                    "Vérification de la connectivité avec " + provider,
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification de la connectivité avec " + provider + " effectuée",
                    response
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la connectivité: " + e.getMessage(), "INTEGRATION_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les logs d'intégration", description = "Récupère les logs des opérations d'intégration")
    @GetMapping("/logs")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<List<IntegrationResponse>>> getIntegrationLogs(
            @RequestParam(required = false) String integrationType,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String status,
            HttpServletRequest httpRequest) {
        try {
            List<IntegrationResponse> logs = integrationService.getIntegrationLogs(integrationType, provider, status);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_INTEGRATION_LOGS",
                    "Integration",
                    null,
                    null,
                    "Liste des logs d'intégration récupérée (type: " + integrationType +
                            ", fournisseur: " + provider + ", statut: " + status + ")",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Logs d'intégration récupérés avec succès", logs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des logs d'intégration: " + e.getMessage(), "INTEGRATION_LOGS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques d'intégration", description = "Récupère les statistiques sur les opérations d'intégration")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getIntegrationStats(
            @RequestParam(required = false) String integrationType,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String period,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> stats = integrationService.getIntegrationStats(integrationType, provider, period);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_INTEGRATION_STATS",
                    "Integration",
                    null,
                    null,
                    "Statistiques d'intégration récupérées (type: " + integrationType +
                            ", fournisseur: " + provider + ", période: " + period + ")",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques d'intégration récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques d'intégration: " + e.getMessage(), "INTEGRATION_STATS_FAILED")
            );
        }
    }
}
