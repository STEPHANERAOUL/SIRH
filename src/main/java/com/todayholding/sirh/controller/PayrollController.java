package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.PayrollAdjustmentRequest;
import com.todayholding.sirh.dto.request.PayrollRequest;
import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payrolls")
@Tag(name = "Paie", description = "Endpoints pour la gestion des bulletins de paie")
public class PayrollController {
    @Autowired
    private PayrollService payrollService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Générer une paie pour un employé", description = "Génère un bulletin de paie pour un employé spécifique")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<PayrollResponse>> generatePayroll(
            @Valid @RequestBody PayrollRequest payrollRequest,
            HttpServletRequest request) {
        try {
            PayrollResponse payrollResponse = payrollService.generatePayroll(
                    payrollRequest.getEmployeeId(),
                    payrollRequest.getMonth()
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "GENERATE_PAYROLL",
                    "Payroll",
                    payrollResponse.getId(),
                    null,
                    "Paie générée pour l'employé " + payrollResponse.getEmployeeMatricule() +
                            " pour le mois " + payrollResponse.getMonth(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paie générée avec succès", payrollResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération de la paie: " + e.getMessage(), "PAYROLL_GENERATION_FAILED")
            );
        }
    }

    @Operation(summary = "Générer des paies pour tous les employés", description = "Génère des bulletins de paie pour tous les employés pour un mois donné")
    @PostMapping("/all")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generatePayrollsForAll(
            @RequestParam YearMonth month,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = payrollService.generatePayrollsForAllEmployees(month);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "GENERATE_ALL_PAYROLLS",
                    "Payroll",
                    null,
                    null,
                    "Paies générées pour tous les employés pour le mois " + month,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Paies générées pour tous les employés avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération des paies pour tous les employés: " + e.getMessage(), "ALL_PAYROLLS_GENERATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les paies", description = "Récupère la liste de toutes les paies avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollSummaryResponse>>> getAllPayrolls(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollSummaryResponse> payrolls = payrollService.getAllPayrolls(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_PAYROLLS",
                    "Payroll",
                    null,
                    null,
                    "Liste des paies récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des paies récupérée avec succès", payrolls));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des paies: " + e.getMessage(), "PAYROLL_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une paie par ID", description = "Récupère les détails d'une paie spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<PayrollResponse>> getPayrollById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return payrollService.getPayrollById(id)
                    .map(payroll -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_PAYROLL",
                                "Payroll",
                                payroll.getId(),
                                null,
                                "Paie consultée: " + payroll.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Paie trouvée", payroll));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la paie: " + e.getMessage(), "PAYROLL_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paies de l'employé connecté", description = "Récupère les bulletins de paie de l'employé actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<PayrollSummaryResponse>>> getMyPayrolls(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollSummaryResponse> payrolls = payrollService.getPayrollsByCurrentUser(username, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_PAYROLLS",
                    "Payroll",
                    null,
                    null,
                    "Liste des paies de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos bulletins de paie récupérés avec succès", payrolls));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos bulletins de paie: " + e.getMessage(), "MY_PAYROLLS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paies par employé", description = "Récupère les bulletins de paie pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollSummaryResponse>>> getPayrollsByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollSummaryResponse> payrolls = payrollService.getPayrollsByEmployee(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLLS_BY_EMPLOYEE",
                    "Payroll",
                    null,
                    null,
                    "Liste des paies pour l'employé " + employeeId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Bulletins de paie de l'employé récupérés avec succès", payrolls));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des bulletins de paie de l'employé: " + e.getMessage(), "PAYROLLS_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paies par mois", description = "Récupère les bulletins de paie pour un mois spécifique")
    @GetMapping("/month/{yearMonth}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollSummaryResponse>>> getPayrollsByMonth(
            @PathVariable String yearMonth,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            YearMonth month = YearMonth.parse(yearMonth);
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollSummaryResponse> payrolls = payrollService.getPayrollsByMonth(month, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLLS_BY_MONTH",
                    "Payroll",
                    null,
                    null,
                    "Liste des paies pour le mois " + yearMonth + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Bulletins de paie par mois récupérés avec succès", payrolls));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Format de mois invalide ou erreur lors de la récupération: " + e.getMessage(), "PAYROLLS_BY_MONTH_FAILED")
            );
        }
    }

    @Operation(summary = "Ajuster une paie", description = "Ajoute un ajustement (bonus, pénalité, etc.) à une paie existante")
    @PostMapping("/{id}/adjust")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<PayrollResponse>> adjustPayroll(
            @PathVariable Long id,
            @Valid @RequestBody PayrollAdjustmentRequest adjustmentRequest,
            HttpServletRequest request) {
        try {
            PayrollResponse payrollResponse = payrollService.adjustPayroll(id, adjustmentRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ADJUST_PAYROLL",
                    "Payroll",
                    payrollResponse.getId(),
                    null,
                    "Paie ajustée: " + payrollResponse.getId() +
                            " avec ajustement de type " + adjustmentRequest.getAdjustmentType() +
                            " et montant " + adjustmentRequest.getAmount(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paie ajustée avec succès", payrollResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'ajustement de la paie: " + e.getMessage(), "PAYROLL_ADJUSTMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Exporter une paie en PDF", description = "Exporte un bulletin de paie au format PDF")
    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<byte[]> exportPayrollToPdf(@PathVariable Long id, HttpServletRequest request) {
        try {
            byte[] pdfBytes = payrollService.exportPayrollToPdf(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("payroll_" + id, "payroll_" + id + ".pdf");

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "EXPORT_PAYROLL_PDF",
                    "Payroll",
                    id,
                    null,
                    "Bulletin de paie " + id + " exporté en PDF",
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Exporter toutes les paies en Excel", description = "Exporte tous les bulletins de paie pour un mois donné au format Excel")
    @GetMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<byte[]> exportPayrollsToExcel(
            @RequestParam YearMonth month,
            HttpServletRequest request) {
        try {
            byte[] excelBytes = payrollService.exportPayrollsToExcel(month);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("payrolls_" + month, "payrolls_" + month + ".xlsx");

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "EXPORT_PAYROLLS_EXCEL",
                    "Payroll",
                    null,
                    null,
                    "Export des paies pour le mois " + month + " en Excel",
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Récupérer les statistiques de paie", description = "Récupère les statistiques sur les paies (montant total, moyenne, etc.)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPayrollStats(
            @RequestParam(required = false) YearMonth month,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = payrollService.getPayrollStats(month);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_STATS",
                    "Payroll",
                    null,
                    null,
                    "Statistiques des paies" + (month != null ? " pour le mois " + month : "") + " récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des paies récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des paies: " + e.getMessage(), "PAYROLL_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Traiter les virements bancaires", description = "Traite les virements bancaires pour les paies en attente")
    @PostMapping("/process-bank-transfers")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processBankTransfers(HttpServletRequest request) {
        try {
            Map<String, Object> result = payrollService.processBankTransfers();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "PROCESS_BANK_TRANSFERS",
                    "Payroll",
                    null,
                    null,
                    "Traitement des virements bancaires pour les paies en attente",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Virements bancaires traités avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors du traitement des virements bancaires: " + e.getMessage(), "BANK_TRANSFERS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paies en attente de virement", description = "Récupère les paies en attente de virement bancaire")
    @GetMapping("/pending-transfers")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollSummaryResponse>>> getPendingBankTransfers(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollSummaryResponse> payrolls = payrollService.getPendingBankTransfers(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PENDING_BANK_TRANSFERS",
                    "Payroll",
                    null,
                    null,
                    "Liste des paies en attente de virement récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paies en attente de virement récupérées avec succès", payrolls));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des paies en attente de virement: " + e.getMessage(), "PENDING_TRANSFERS_FAILED")
            );
        }
    }
}