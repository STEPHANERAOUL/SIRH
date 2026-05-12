package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.AuditLogResponse;
import com.todayholding.sirh.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit-logs")
@Tag(name = "Journaux d'Audit", description = "Endpoints pour la gestion des journaux d'audit")
public class AuditLogController {
    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Lister tous les journaux d'audit", description = "Récupère la liste de tous les journaux d'audit avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAllAuditLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<AuditLogResponse> auditLogs = auditLogService.getAllAuditLogs(
                    userId, entityType, action, entityId, startDate, endDate, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_AUDIT_LOGS",
                    "AuditLog",
                    null,
                    null,
                    "Liste des journaux d'audit récupérée avec filtres: userId=" + userId +
                            ", entityType=" + entityType + ", action=" + action +
                            ", entityId=" + entityId + ", période=" + startDate + " à " + endDate,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des journaux d'audit récupérée avec succès", auditLogs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des journaux d'audit: " + e.getMessage(), "AUDIT_LOG_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un journal d'audit par ID", description = "Récupère les détails d'un journal d'audit spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<AuditLogResponse>> getAuditLogById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return auditLogService.getAuditLogById(id)
                    .map(auditLog -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_AUDIT_LOG",
                                "AuditLog",
                                auditLog.getId(),
                                null,
                                "Journal d'audit consulté: " + auditLog.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Journal d'audit trouvé", auditLog));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du journal d'audit: " + e.getMessage(), "AUDIT_LOG_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les journaux d'audit par utilisateur", description = "Récupère les journaux d'audit pour un utilisateur spécifique")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAuditLogsByUser(
            @PathVariable Long userId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<AuditLogResponse> auditLogs = auditLogService.getAuditLogsByUser(userId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_AUDIT_LOGS_BY_USER",
                    "AuditLog",
                    null,
                    null,
                    "Liste des journaux d'audit pour l'utilisateur " + userId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Journaux d'audit de l'utilisateur récupérés avec succès", auditLogs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des journaux d'audit de l'utilisateur: " + e.getMessage(), "AUDIT_LOGS_BY_USER_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les journaux d'audit par type d'entité", description = "Récupère les journaux d'audit pour un type d'entité spécifique")
    @GetMapping("/entity/{entityType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAuditLogsByEntityType(
            @PathVariable String entityType,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<AuditLogResponse> auditLogs = auditLogService.getAuditLogsByEntityType(entityType, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_AUDIT_LOGS_BY_ENTITY",
                    "AuditLog",
                    null,
                    null,
                    "Liste des journaux d'audit pour le type d'entité " + entityType + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Journaux d'audit par type d'entité récupérés avec succès", auditLogs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des journaux d'audit par type d'entité: " + e.getMessage(), "AUDIT_LOGS_BY_ENTITY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des journaux d'audit", description = "Récupère les statistiques sur les journaux d'audit (par action, type d'entité, utilisateur)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAuditLogStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = auditLogService.getAuditLogStats(startDate, endDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_AUDIT_LOG_STATS",
                    "AuditLog",
                    null,
                    null,
                    "Statistiques des journaux d'audit" +
                            (startDate != null && endDate != null ? " entre " + startDate + " et " + endDate : "") + " récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des journaux d'audit récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des journaux d'audit: " + e.getMessage(), "AUDIT_LOG_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des journaux d'audit", description = "Recherche des journaux d'audit par action, type d'entité, etc.")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> searchAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<AuditLogResponse> auditLogs = auditLogService.searchAuditLogs(
                    action, entityType, userId, entityId, startDate, endDate, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_AUDIT_LOGS",
                    "AuditLog",
                    null,
                    null,
                    "Recherche de journaux d'audit avec les critères: action=" + action +
                            ", entityType=" + entityType + ", userId=" + userId +
                            ", entityId=" + entityId + ", période=" + startDate + " à " + endDate,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", auditLogs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de journaux d'audit: " + e.getMessage(), "AUDIT_LOG_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Exporter les journaux d'audit en Excel", description = "Exporte les journaux d'audit au format Excel")
    @GetMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportAuditLogsToExcel(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        try {
            byte[] excelBytes = auditLogService.exportAuditLogsToExcel(
                    userId, entityType, action, entityId, startDate, endDate
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("audit_logs", "audit_logs.xlsx");

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "EXPORT_AUDIT_LOGS",
                    "AuditLog",
                    null,
                    null,
                    "Export des journaux d'audit en Excel avec filtres: userId=" + userId +
                            ", entityType=" + entityType + ", action=" + action +
                            ", entityId=" + entityId + ", période=" + startDate + " à " + endDate,
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }
}