package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.PayrollTaxDetailResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.PayrollTaxDetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payroll-tax-details")
@Tag(name = "Détails des Taxes de Paie", description = "Endpoints pour la gestion des détails des taxes appliquées aux bulletins de paie")
public class PayrollTaxDetailController {

    @Autowired
    private PayrollTaxDetailService payrollTaxDetailService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Lister les détails des taxes pour une paie", description = "Récupère la liste des détails des taxes pour un bulletin de paie spécifique")
    @GetMapping("/payroll/{payrollId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<PayrollTaxDetailResponse>>> getTaxDetailsByPayroll(
            @PathVariable Long payrollId,
            HttpServletRequest request) {
        try {
            List<PayrollTaxDetailResponse> taxDetails = payrollTaxDetailService.getTaxDetailsByPayroll(payrollId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_TAX_DETAILS",
                    "PayrollTaxDetail",
                    null,
                    null,
                    "Détails des taxes pour la paie " + payrollId + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Détails des taxes de la paie récupérés avec succès",
                    taxDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des détails des taxes: " + e.getMessage(), "TAX_DETAILS_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un détail de taxe par ID", description = "Récupère les détails d'une taxe spécifique appliquée à une paie")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<PayrollTaxDetailResponse>> getTaxDetailById(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            return payrollTaxDetailService.getTaxDetailById(id)
                    .map(taxDetail -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_PAYROLL_TAX_DETAIL",
                                "PayrollTaxDetail",
                                taxDetail.getId(),
                                null,
                                "Détail de taxe consulté: " + taxDetail.getTaxName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Détail de taxe trouvé", taxDetail));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du détail de taxe: " + e.getMessage(), "TAX_DETAIL_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Calculer les détails des taxes pour une paie", description = "Calcule et retourne les détails des taxes pour un salaire donné et un ensemble de taxes")
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<PayrollTaxDetailResponse>>> calculateTaxDetails(
            @RequestParam double salary,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            List<PayrollTaxDetailResponse> taxDetails = payrollTaxDetailService.calculateTaxDetails(salary, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CALCULATE_TAX_DETAILS",
                    "PayrollTaxDetail",
                    null,
                    null,
                    "Détails des taxes calculés pour un salaire de " + salary + " " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Détails des taxes calculés avec succès",
                    taxDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du calcul des détails des taxes: " + e.getMessage(), "TAX_DETAILS_CALCULATION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le résumé des taxes pour une paie", description = "Récupère un résumé des taxes (montant total, répartition) pour une paie")
    @GetMapping("/payroll/{payrollId}/summary")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTaxDetailsSummaryByPayroll(
            @PathVariable Long payrollId,
            HttpServletRequest request) {
        try {
            Map<String, Object> summary = payrollTaxDetailService.getTaxDetailsSummaryByPayroll(payrollId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TAX_DETAILS_SUMMARY",
                    "PayrollTaxDetail",
                    null,
                    null,
                    "Résumé des détails des taxes pour la paie " + payrollId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Résumé des détails des taxes récupéré avec succès",
                    summary
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du résumé des détails des taxes: " + e.getMessage(), "TAX_DETAILS_SUMMARY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les détails des taxes par type", description = "Récupère les détails des taxes pour une paie, groupés par type (SOCIAL, PATRONAL, IMPOT)")
    @GetMapping("/payroll/{payrollId}/by-type")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, List<PayrollTaxDetailResponse>>>> getTaxDetailsByType(
            @PathVariable Long payrollId,
            HttpServletRequest request) {
        try {
            Map<String, List<PayrollTaxDetailResponse>> taxDetailsByType = payrollTaxDetailService.getTaxDetailsByType(payrollId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TAX_DETAILS_BY_TYPE",
                    "PayrollTaxDetail",
                    null,
                    null,
                    "Détails des taxes par type pour la paie " + payrollId + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Détails des taxes par type récupérés avec succès",
                    taxDetailsByType
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des détails des taxes par type: " + e.getMessage(), "TAX_DETAILS_BY_TYPE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les détails des taxes par contribution", description = "Récupère les détails des taxes pour une paie, séparés en contributions salariales et patronales")
    @GetMapping("/payroll/{payrollId}/by-contribution")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, List<PayrollTaxDetailResponse>>>> getTaxDetailsByContribution(
            @PathVariable Long payrollId,
            HttpServletRequest request) {
        try {
            Map<String, List<PayrollTaxDetailResponse>> taxDetailsByContribution = payrollTaxDetailService.getTaxDetailsByContribution(payrollId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TAX_DETAILS_BY_CONTRIBUTION",
                    "PayrollTaxDetail",
                    null,
                    null,
                    "Détails des taxes par contribution pour la paie " + payrollId + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Détails des taxes par contribution récupérés avec succès",
                    taxDetailsByContribution
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des détails des taxes par contribution: " + e.getMessage(), "TAX_DETAILS_BY_CONTRIBUTION_FAILED")
            );
        }
    }
}