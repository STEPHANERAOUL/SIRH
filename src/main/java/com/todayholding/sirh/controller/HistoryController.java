package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
@Tag(name = "Historiques", description = "Endpoints pour la gestion des historiques (contrats, employés, etc.)")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Récupérer l'historique des contrats d'un employé", description = "Récupère l'historique des contrats pour un employé spécifique")
    @GetMapping("/employee/{employeeId}/contracts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getEmployeeContractHistory(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getEmployeeContractHistory(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_CONTRACT_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des contrats de l'employé " + employeeId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des contrats de l'employé récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des contrats: " + e.getMessage(), "CONTRACT_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des postes d'un employé", description = "Récupère l'historique des postes occupés par un employé")
    @GetMapping("/employee/{employeeId}/positions")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getEmployeePositionHistory(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getEmployeePositionHistory(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_POSITION_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des postes de l'employé " + employeeId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des postes de l'employé récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des postes: " + e.getMessage(), "POSITION_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des salaires d'un employé", description = "Récupère l'historique des salaires d'un employé")
    @GetMapping("/employee/{employeeId}/salaries")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getEmployeeSalaryHistory(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getEmployeeSalaryHistory(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_SALARY_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des salaires de l'employé " + employeeId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des salaires de l'employé récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des salaires: " + e.getMessage(), "SALARY_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des congés d'un employé", description = "Récupère l'historique des congés d'un employé")
    @GetMapping("/employee/{employeeId}/leaves")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getEmployeeLeaveHistory(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getEmployeeLeaveHistory(
                    employeeId, type, status, startDate, endDate, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_LEAVE_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des congés de l'employé " + employeeId + " récupéré (type: " + type +
                            ", statut: " + status + ", période: " + startDate + " à " + endDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des congés de l'employé récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des congés: " + e.getMessage(), "LEAVE_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des modifications d'un employé", description = "Récupère l'historique des modifications apportées à un employé")
    @GetMapping("/employee/{employeeId}/modifications")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getEmployeeModificationHistory(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getEmployeeModificationHistory(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_MODIFICATION_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des modifications de l'employé " + employeeId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des modifications de l'employé récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des modifications: " + e.getMessage(), "MODIFICATION_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des modifications d'un département", description = "Récupère l'historique des modifications apportées à un département")
    @GetMapping("/department/{departmentId}/modifications")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getDepartmentModificationHistory(
            @PathVariable Long departmentId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getDepartmentModificationHistory(departmentId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_DEPARTMENT_MODIFICATION_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des modifications du département " + departmentId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des modifications du département récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des modifications du département: " + e.getMessage(), "DEPARTMENT_MODIFICATION_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des modifications d'un contrat", description = "Récupère l'historique des modifications apportées à un contrat")
    @GetMapping("/contract/{contractId}/modifications")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getContractModificationHistory(
            @PathVariable Long contractId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getContractModificationHistory(contractId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CONTRACT_MODIFICATION_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des modifications du contrat " + contractId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des modifications du contrat récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des modifications du contrat: " + e.getMessage(), "CONTRACT_MODIFICATION_HISTORY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'historique des modifications d'une paie", description = "Récupère l'historique des modifications apportées à une paie")
    @GetMapping("/payroll/{payrollId}/modifications")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getPayrollModificationHistory(
            @PathVariable Long payrollId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<Map<String, Object>> history = historyService.getPayrollModificationHistory(payrollId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_MODIFICATION_HISTORY",
                    "History",
                    null,
                    null,
                    "Historique des modifications de la paie " + payrollId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Historique des modifications de la paie récupéré avec succès",
                    history
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'historique des modifications de la paie: " + e.getMessage(), "PAYROLL_MODIFICATION_HISTORY_FAILED")
            );
        }
    }
}