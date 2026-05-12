package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.LeaveBalanceResponse;
import com.todayholding.sirh.dto.response.LeaveBalanceSummaryResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.LeaveBalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-balances")
@Tag(name = "Soldes de Congés", description = "Endpoints pour la gestion des soldes de congés")
public class LeaveBalanceController {
    @Autowired
    private LeaveBalanceService leaveBalanceService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Récupérer les soldes de congés de l'employé connecté", description = "Récupère les soldes de congés de l'employé actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getMyLeaveBalances(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<LeaveBalanceResponse> balances = leaveBalanceService.getLeaveBalancesByCurrentUser(username);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_LEAVE_BALANCES",
                    "LeaveBalance",
                    null,
                    null,
                    "Soldes de congés de l'utilisateur connecté récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos soldes de congés récupérés avec succès", balances));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos soldes de congés: " + e.getMessage(), "MY_LEAVE_BALANCES_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les soldes de congés d'un employé", description = "Récupère les soldes de congés pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getLeaveBalancesByEmployee(
            @PathVariable Long employeeId,
            HttpServletRequest request) {
        try {
            List<LeaveBalanceResponse> balances = leaveBalanceService.getLeaveBalancesByEmployee(employeeId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_BALANCES_BY_EMPLOYEE",
                    "LeaveBalance",
                    null,
                    null,
                    "Soldes de congés de l'employé " + employeeId + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Soldes de congés de l'employé récupérés avec succès", balances));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des soldes de congés de l'employé: " + e.getMessage(), "LEAVE_BALANCES_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le résumé des soldes de congés de l'employé connecté", description = "Récupère un résumé des soldes de congés pour l'employé connecté")
    @GetMapping("/me/summary")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceSummaryResponse>>> getMyLeaveBalancesSummary(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<LeaveBalanceSummaryResponse> summary = leaveBalanceService.getLeaveBalancesSummaryByCurrentUser(username);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_LEAVE_BALANCES_SUMMARY",
                    "LeaveBalance",
                    null,
                    null,
                    "Résumé des soldes de congés de l'utilisateur connecté récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résumé de vos soldes de congés récupéré avec succès", summary));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du résumé de vos soldes de congés: " + e.getMessage(), "MY_LEAVE_BALANCES_SUMMARY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les soldes de congés par département", description = "Récupère les soldes de congés pour un département spécifique")
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getLeaveBalancesByDepartment(
            @PathVariable Long departmentId,
            @RequestParam int year,
            HttpServletRequest request) {
        try {
            List<LeaveBalanceResponse> balances = leaveBalanceService.getLeaveBalancesByDepartment(departmentId, year);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_BALANCES_BY_DEPARTMENT",
                    "LeaveBalance",
                    null,
                    null,
                    "Soldes de congés du département " + departmentId + " pour l'année " + year + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Soldes de congés du département récupérés avec succès", balances));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des soldes de congés du département: " + e.getMessage(), "LEAVE_BALANCES_BY_DEPARTMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour les soldes de congés", description = "Met à jour les soldes de congés pour tous les employés (tâche administrative)")
    @PostMapping("/update")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> updateLeaveBalances(
            @RequestParam int year,
            HttpServletRequest request) {
        try {
            leaveBalanceService.updateAllLeaveBalances(year);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_ALL_LEAVE_BALANCES",
                    "LeaveBalance",
                    null,
                    null,
                    "Mise à jour des soldes de congés pour tous les employés pour l'année " + year,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Soldes de congés mis à jour avec succès pour tous les employés"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la mise à jour des soldes de congés: " + e.getMessage(), "LEAVE_BALANCES_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les soldes de congés par type", description = "Récupère les soldes de congés pour un type de congé spécifique")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getLeaveBalancesByType(
            @PathVariable String type,
            @RequestParam int year,
            HttpServletRequest request) {
        try {
            List<LeaveBalanceResponse> balances = leaveBalanceService.getLeaveBalancesByType(type, year);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_BALANCES_BY_TYPE",
                    "LeaveBalance",
                    null,
                    null,
                    "Soldes de congés de type " + type + " pour l'année " + year + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Soldes de congés par type récupérés avec succès", balances));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des soldes de congés par type: " + e.getMessage(), "LEAVE_BALANCES_BY_TYPE_FAILED")
            );
        }
    }
}
