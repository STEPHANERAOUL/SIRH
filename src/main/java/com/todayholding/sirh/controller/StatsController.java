package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "Statistiques", description = "Endpoints pour les statistiques globales du système")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Récupérer les statistiques globales du système", description = "Récupère les statistiques globales (nombre d'employés, de départements, etc.)")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGlobalStats(HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getGlobalStats();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_GLOBAL_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques globales du système récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques globales récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques globales: " + e.getMessage(), "GLOBAL_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des employés", description = "Récupère les statistiques sur les employés (par département, poste, statut, etc.)")
    @GetMapping("/employees")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEmployeeStats(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getEmployeeStats(departmentId, status);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des employés récupérées (département: " + departmentId + ", statut: " + status + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des employés récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des employés: " + e.getMessage(), "EMPLOYEE_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des congés", description = "Récupère les statistiques sur les congés (par type, statut, département, etc.)")
    @GetMapping("/leaves")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLeaveStats(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getLeaveStats(type, status, departmentId, startDate, endDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des congés récupérées (type: " + type + ", statut: " + status +
                            ", département: " + departmentId + ", période: " + startDate + " à " + endDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des congés récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des congés: " + e.getMessage(), "LEAVE_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques de paie", description = "Récupère les statistiques sur la paie (montant total, moyenne, par département, etc.)")
    @GetMapping("/payrolls")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPayrollStats(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getPayrollStats(departmentId, startDate, endDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques de paie récupérées (département: " + departmentId +
                            ", période: " + startDate + " à " + endDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques de paie récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques de paie: " + e.getMessage(), "PAYROLL_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des pointages", description = "Récupère les statistiques sur les pointages (heures travaillées, retards, etc.)")
    @GetMapping("/time-entries")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTimeEntryStats(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getTimeEntryStats(departmentId, employeeId, startDate, endDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRY_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des pointages récupérées (département: " + departmentId +
                            ", employé: " + employeeId +
                            ", période: " + startDate + " à " + endDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des pointages récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des pointages: " + e.getMessage(), "TIME_ENTRY_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des contrats", description = "Récupère les statistiques sur les contrats (par type, statut, expiration, etc.)")
    @GetMapping("/contracts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getContractStats(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getContractStats(type, status, departmentId, expiryDate);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CONTRACT_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des contrats récupérées (type: " + type +
                            ", statut: " + status +
                            ", département: " + departmentId +
                            ", date d'expiration: " + expiryDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des contrats récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des contrats: " + e.getMessage(), "CONTRACT_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des utilisateurs", description = "Récupère les statistiques sur les utilisateurs (par rôle, statut, activité, etc.)")
    @GetMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isActive,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getUserStats(role, isActive);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_USER_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des utilisateurs récupérées (rôle: " + role + ", actif: " + isActive + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des utilisateurs récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des utilisateurs: " + e.getMessage(), "USER_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des documents", description = "Récupère les statistiques sur les documents (par catégorie, taille, etc.)")
    @GetMapping("/documents")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDocumentStats(
            @RequestParam(required = false) String category,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = statsService.getDocumentStats(category);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_DOCUMENT_STATS",
                    "Stats",
                    null,
                    null,
                    "Statistiques des documents récupérées (catégorie: " + category + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des documents récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des documents: " + e.getMessage(), "DOCUMENT_STATS_FAILED")
            );
        }
    }
}