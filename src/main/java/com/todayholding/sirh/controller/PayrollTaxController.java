package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.PayrollTaxRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.PayrollTaxResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.PayrollTaxService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/payroll-taxes")
@Tag(name = "Taxes de Paie", description = "Endpoints pour la gestion des taxes de paie")
public class PayrollTaxController {
    @Autowired
    private PayrollTaxService payrollTaxService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer une taxe de paie", description = "Crée une nouvelle taxe pour les bulletins de paie")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<PayrollTaxResponse>> createPayrollTax(
            @Valid @RequestBody PayrollTaxRequest payrollTaxRequest,
            HttpServletRequest request) {
        try {
            PayrollTaxResponse response = payrollTaxService.createPayrollTax(payrollTaxRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_PAYROLL_TAX",
                    "PayrollTax",
                    response.getId(),
                    null,
                    "Taxe de paie créée: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxe de paie créée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de la taxe de paie: " + e.getMessage(), "PAYROLL_TAX_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les taxes de paie", description = "Récupère la liste de toutes les taxes de paie avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollTaxResponse>>> getAllPayrollTaxes(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollTaxResponse> taxes = payrollTaxService.getAllPayrollTaxes(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_PAYROLL_TAXES",
                    "PayrollTax",
                    null,
                    null,
                    "Liste des taxes de paie récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des taxes de paie récupérée avec succès", taxes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des taxes de paie: " + e.getMessage(), "PAYROLL_TAX_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une taxe de paie par ID", description = "Récupère les détails d'une taxe de paie spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<PayrollTaxResponse>> getPayrollTaxById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return payrollTaxService.getPayrollTaxById(id)
                    .map(tax -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_PAYROLL_TAX",
                                "PayrollTax",
                                tax.getId(),
                                null,
                                "Taxe de paie consultée: " + tax.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Taxe de paie trouvée", tax));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la taxe de paie: " + e.getMessage(), "PAYROLL_TAX_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les taxes de paie par pays", description = "Récupère les taxes de paie pour un pays spécifique")
    @GetMapping("/country/{countryCode}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollTaxResponse>>> getPayrollTaxesByCountry(
            @PathVariable String countryCode,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollTaxResponse> taxes = payrollTaxService.getPayrollTaxesByCountry(countryCode, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_TAXES_BY_COUNTRY",
                    "PayrollTax",
                    null,
                    null,
                    "Liste des taxes de paie pour le pays " + countryCode + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxes de paie par pays récupérées avec succès", taxes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des taxes de paie par pays: " + e.getMessage(), "PAYROLL_TAXES_BY_COUNTRY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les taxes de paie par type", description = "Récupère les taxes de paie pour un type spécifique (SOCIAL, PATRONAL, IMPOT, AUTRE)")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollTaxResponse>>> getPayrollTaxesByType(
            @PathVariable String type,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollTaxResponse> taxes = payrollTaxService.getPayrollTaxesByType(type, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_PAYROLL_TAXES_BY_TYPE",
                    "PayrollTax",
                    null,
                    null,
                    "Liste des taxes de paie de type " + type + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxes de paie par type récupérées avec succès", taxes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des taxes de paie par type: " + e.getMessage(), "PAYROLL_TAXES_BY_TYPE_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour une taxe de paie", description = "Met à jour une taxe de paie existante")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<PayrollTaxResponse>> updatePayrollTax(
            @PathVariable Long id,
            @Valid @RequestBody PayrollTaxRequest payrollTaxRequest,
            HttpServletRequest request) {
        try {
            PayrollTaxResponse response = payrollTaxService.updatePayrollTax(id, payrollTaxRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_PAYROLL_TAX",
                    "PayrollTax",
                    response.getId(),
                    null,
                    "Taxe de paie mise à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxe de paie mise à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de la taxe de paie: " + e.getMessage(), "PAYROLL_TAX_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer une taxe de paie", description = "Supprime une taxe de paie")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePayrollTax(@PathVariable Long id, HttpServletRequest request) {
        try {
            payrollTaxService.deletePayrollTax(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_PAYROLL_TAX",
                    "PayrollTax",
                    id,
                    null,
                    "Taxe de paie supprimée avec l'ID: " + id,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxe de paie supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de la taxe de paie: " + e.getMessage(), "PAYROLL_TAX_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Calculer les taxes pour un salaire", description = "Calcule les montants des taxes pour un salaire donné")
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Double>>> calculateTaxes(
            @RequestParam double salary,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            Map<String, Double> taxCalculations = payrollTaxService.calculateTaxesForSalary(salary, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CALCULATE_TAXES",
                    "PayrollTax",
                    null,
                    null,
                    "Calcul des taxes pour un salaire de " + salary + " " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Calcul des taxes effectué avec succès", taxCalculations));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du calcul des taxes: " + e.getMessage(), "TAX_CALCULATION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les taxes de paie actives", description = "Récupère la liste des taxes de paie actives")
    @GetMapping("/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<PayrollTaxResponse>>> getActivePayrollTaxes(HttpServletRequest request) {
        try {
            List<PayrollTaxResponse> taxes = payrollTaxService.getActivePayrollTaxes();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_ACTIVE_PAYROLL_TAXES",
                    "PayrollTax",
                    null,
                    null,
                    "Liste des taxes de paie actives récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Taxes de paie actives récupérées avec succès", taxes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des taxes de paie actives: " + e.getMessage(), "ACTIVE_PAYROLL_TAXES_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des taxes de paie", description = "Recherche des taxes de paie par nom ou description")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<PayrollTaxResponse>>> searchPayrollTaxes(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<PayrollTaxResponse> taxes = payrollTaxService.searchPayrollTaxes(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_PAYROLL_TAXES",
                    "PayrollTax",
                    null,
                    null,
                    "Recherche de taxes de paie avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", taxes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de taxes de paie: " + e.getMessage(), "PAYROLL_TAX_SEARCH_FAILED")
            );
        }
    }
}
