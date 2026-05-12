package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/maintenance")
@Tag(name = "Maintenance", description = "Endpoints pour les opérations de maintenance du système")
public class MaintenanceController {

    @Autowired
    private MaintenanceService maintenanceService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Nettoyer les données obsolètes", description = "Nettoie les données obsolètes (audit logs, notifications lues, etc.)")
    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanupOldData(
            @RequestParam(required = false, defaultValue = "30") int days,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.cleanupOldData(days);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CLEANUP_OLD_DATA",
                    "Maintenance",
                    null,
                    null,
                    "Nettoyage des données obsolètes (plus de " + days + " jours) effectué",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Nettoyage des données obsolètes effectué avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du nettoyage des données: " + e.getMessage(), "CLEANUP_FAILED")
            );
        }
    }

    @Operation(summary = "Recalculer les soldes de congés", description = "Recalcule les soldes de congés pour tous les employés")
    @PostMapping("/recalculate-leave-balances")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> recalculateLeaveBalances(
            @RequestParam int year,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.recalculateLeaveBalances(year);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "RECALCULATE_LEAVE_BALANCES",
                    "Maintenance",
                    null,
                    null,
                    "Recalcul des soldes de congés pour l'année " + year + " effectué",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Recalcul des soldes de congés effectué avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du recalcul des soldes de congés: " + e.getMessage(), "LEAVE_BALANCES_RECALCULATION_FAILED")
            );
        }
    }

    @Operation(summary = "Recalculer les paies", description = "Recalcule les paies pour une période donnée")
    @PostMapping("/recalculate-payrolls")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> recalculatePayrolls(
            @RequestParam String startDate,
            @RequestParam String endDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.recalculatePayrolls(startDate, endDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "RECALCULATE_PAYROLLS",
                    "Maintenance",
                    null,
                    null,
                    "Recalcul des paies entre " + startDate + " et " + endDate + " effectué",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Recalcul des paies effectué avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du recalcul des paies: " + e.getMessage(), "PAYROLLS_RECALCULATION_FAILED")
            );
        }
    }

    @Operation(summary = "Optimiser la base de données", description = "Effectue des opérations d'optimisation sur la base de données")
    @PostMapping("/optimize-db")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> optimizeDatabase(HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.optimizeDatabase();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "OPTIMIZE_DATABASE",
                    "Maintenance",
                    null,
                    null,
                    "Optimisation de la base de données effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Optimisation de la base de données effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de l'optimisation de la base de données: " + e.getMessage(), "DB_OPTIMIZATION_FAILED")
            );
        }
    }

    @Operation(summary = "Sauvegarder la base de données", description = "Effectue une sauvegarde de la base de données")
    @PostMapping("/backup-db")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> backupDatabase(HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.backupDatabase();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "BACKUP_DATABASE",
                    "Maintenance",
                    null,
                    null,
                    "Sauvegarde de la base de données effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Sauvegarde de la base de données effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la sauvegarde de la base de données: " + e.getMessage(), "DB_BACKUP_FAILED")
            );
        }
    }

    @Operation(summary = "Restaurer la base de données", description = "Restaure la base de données depuis une sauvegarde")
    @PostMapping("/restore-db")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> restoreDatabase(
            @RequestParam String backupFile,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.restoreDatabase(backupFile);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "RESTORE_DATABASE",
                    "Maintenance",
                    null,
                    null,
                    "Restauration de la base de données depuis " + backupFile + " effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Restauration de la base de données effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la restauration de la base de données: " + e.getMessage(), "DB_RESTORE_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour les index de la base de données", description = "Met à jour les index de la base de données pour améliorer les performances")
    @PostMapping("/update-db-indexes")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDatabaseIndexes(HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.updateDatabaseIndexes();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_DB_INDEXES",
                    "Maintenance",
                    null,
                    null,
                    "Mise à jour des index de la base de données effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Mise à jour des index de la base de données effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la mise à jour des index: " + e.getMessage(), "DB_INDEXES_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Vider le cache", description = "Vide le cache de l'application (Redis)")
    @PostMapping("/clear-cache")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> clearCache(HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.clearCache();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CLEAR_CACHE",
                    "Maintenance",
                    null,
                    null,
                    "Cache vidé",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Cache vidé avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du vidage du cache: " + e.getMessage(), "CACHE_CLEAR_FAILED")
            );
        }
    }

    @Operation(summary = "Relancer les tâches planifiées", description = "Relance manuellement les tâches planifiées")
    @PostMapping("/trigger-scheduled-tasks")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> triggerScheduledTasks(
            @RequestParam(required = false) String taskName,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = maintenanceService.triggerScheduledTasks(taskName);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "TRIGGER_SCHEDULED_TASKS",
                    "Maintenance",
                    null,
                    null,
                    "Tâches planifiées relancées" + (taskName != null ? " (" + taskName + ")" : ""),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Tâches planifiées relancées avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du relancement des tâches planifiées: " + e.getMessage(), "SCHEDULED_TASKS_TRIGGER_FAILED")
            );
        }
    }
}