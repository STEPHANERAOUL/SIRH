package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.DashboardFilterRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.DashboardResponse;
import com.todayholding.sirh.dto.response.ManagerDashboardResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.DashboardService;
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
@RequestMapping("/api/dashboard")
@Tag(name = "Tableaux de Bord", description = "Endpoints pour les tableaux de bord (Admin, RH, Managers)")
public class DashboardController {
    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Récupérer le tableau de bord Admin/RH", description = "Récupère le tableau de bord complet pour les administrateurs et RH")
    @PostMapping("/admin")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<DashboardResponse>> getAdminDashboard(
            @Valid @RequestBody(required = false) DashboardFilterRequest filterRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            DashboardResponse dashboard = dashboardService.getAdminDashboard(filterRequest, username);

            auditLogService.logAction(
                    username,
                    "VIEW_ADMIN_DASHBOARD",
                    "Dashboard",
                    null,
                    null,
                    "Tableau de bord Admin/RH consulté avec les filtres: " + (filterRequest != null ? filterRequest.toString() : "aucun"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tableau de bord Admin/RH récupéré avec succès", dashboard));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du tableau de bord Admin/RH: " + e.getMessage(), "ADMIN_DASHBOARD_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le tableau de bord Manager", description = "Récupère le tableau de bord pour les managers")
    @PostMapping("/manager")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<ManagerDashboardResponse>> getManagerDashboard(
            @Valid @RequestBody(required = false) DashboardFilterRequest filterRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ManagerDashboardResponse dashboard = dashboardService.getManagerDashboard(filterRequest, username);

            auditLogService.logAction(
                    username,
                    "VIEW_MANAGER_DASHBOARD",
                    "Dashboard",
                    null,
                    null,
                    "Tableau de bord Manager consulté avec les filtres: " + (filterRequest != null ? filterRequest.toString() : "aucun"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tableau de bord Manager récupéré avec succès", dashboard));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du tableau de bord Manager: " + e.getMessage(), "MANAGER_DASHBOARD_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le tableau de bord Employé", description = "Récupère le tableau de bord pour les employés")
    @PostMapping("/employee")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<DashboardResponse>> getEmployeeDashboard(
            @Valid @RequestBody(required = false) DashboardFilterRequest filterRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            DashboardResponse dashboard = dashboardService.getEmployeeDashboard(filterRequest, username);

            auditLogService.logAction(
                    username,
                    "VIEW_EMPLOYEE_DASHBOARD",
                    "Dashboard",
                    null,
                    null,
                    "Tableau de bord Employé consulté avec les filtres: " + (filterRequest != null ? filterRequest.toString() : "aucun"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tableau de bord Employé récupéré avec succès", dashboard));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du tableau de bord Employé: " + e.getMessage(), "EMPLOYEE_DASHBOARD_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques globales", description = "Récupère les statistiques globales pour le tableau de bord")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGlobalStats(
            @RequestParam(required = false) String period,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = dashboardService.getGlobalStats(period);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_GLOBAL_STATS",
                    "Dashboard",
                    null,
                    null,
                    "Statistiques globales récupérées pour la période: " + period,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques globales récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques globales: " + e.getMessage(), "GLOBAL_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les alertes du tableau de bord", description = "Récupère les alertes pour le tableau de bord (contrats expirés, congés en attente, etc.)")
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDashboardAlerts(
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<Map<String, Object>> alerts = dashboardService.getDashboardAlerts(username);

            auditLogService.logAction(
                    username,
                    "VIEW_DASHBOARD_ALERTS",
                    "Dashboard",
                    null,
                    null,
                    "Alertes du tableau de bord récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Alertes du tableau de bord récupérées avec succès", alerts));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des alertes du tableau de bord: " + e.getMessage(), "DASHBOARD_ALERTS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les données des graphiques", description = "Récupère les données pour les graphiques du tableau de bord")
    @PostMapping("/charts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getChartData(
            @Valid @RequestBody DashboardFilterRequest filterRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Map<String, Object> chartData = dashboardService.getChartData(filterRequest, username);

            auditLogService.logAction(
                    username,
                    "VIEW_CHART_DATA",
                    "Dashboard",
                    null,
                    null,
                    "Données des graphiques récupérées avec les filtres: " + (filterRequest != null ? filterRequest.toString() : "aucun"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Données des graphiques récupérées avec succès", chartData));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des données des graphiques: " + e.getMessage(), "CHART_DATA_FAILED")
            );
        }
    }
}