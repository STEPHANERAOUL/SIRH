package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.CompanyRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.CompanyResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@Tag(name = "Entreprises", description = "Endpoints pour la gestion des informations sur l'entreprise")
public class CompanyController {
    @Autowired
    private CompanyService companyService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer une entreprise", description = "Crée une nouvelle entreprise dans le système")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CompanyRequest companyRequest,
            HttpServletRequest request) {
        try {
            CompanyResponse response = companyService.createCompany(companyRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_COMPANY",
                    "Company",
                    response.getId(),
                    null,
                    "Entreprise créée: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Entreprise créée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de l'entreprise: " + e.getMessage(), "COMPANY_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les entreprises", description = "Récupère la liste de toutes les entreprises")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies(HttpServletRequest request) {
        try {
            List<CompanyResponse> companies = companyService.getAllCompanies();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_COMPANIES",
                    "Company",
                    null,
                    null,
                    "Liste des entreprises récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des entreprises récupérée avec succès", companies));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des entreprises: " + e.getMessage(), "COMPANY_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'entreprise active", description = "Récupère les informations de l'entreprise active")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<CompanyResponse>> getActiveCompany(HttpServletRequest request) {
        try {
            return companyService.getActiveCompany()
                    .map(company -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_ACTIVE_COMPANY",
                                "Company",
                                company.getId(),
                                null,
                                "Entreprise active consultée: " + company.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Entreprise active trouvée", company));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'entreprise active: " + e.getMessage(), "ACTIVE_COMPANY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une entreprise par ID", description = "Récupère les détails d'une entreprise spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return companyService.getCompanyById(id)
                    .map(company -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_COMPANY",
                                "Company",
                                company.getId(),
                                null,
                                "Entreprise consultée: " + company.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Entreprise trouvée", company));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'entreprise: " + e.getMessage(), "COMPANY_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour une entreprise", description = "Met à jour les informations d'une entreprise existante")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest companyRequest,
            HttpServletRequest request) {
        try {
            CompanyResponse response = companyService.updateCompany(id, companyRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_COMPANY",
                    "Company",
                    response.getId(),
                    null,
                    "Entreprise mise à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Entreprise mise à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de l'entreprise: " + e.getMessage(), "COMPANY_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Activer une entreprise", description = "Active une entreprise spécifique")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> activateCompany(@PathVariable Long id, HttpServletRequest request) {
        try {
            CompanyResponse response = companyService.activateCompany(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ACTIVATE_COMPANY",
                    "Company",
                    response.getId(),
                    null,
                    "Entreprise activée: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Entreprise activée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation de l'entreprise: " + e.getMessage(), "COMPANY_ACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver une entreprise", description = "Désactive une entreprise spécifique")
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> deactivateCompany(@PathVariable Long id, HttpServletRequest request) {
        try {
            CompanyResponse response = companyService.deactivateCompany(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DEACTIVATE_COMPANY",
                    "Company",
                    response.getId(),
                    null,
                    "Entreprise désactivée: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Entreprise désactivée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la désactivation de l'entreprise: " + e.getMessage(), "COMPANY_DEACTIVATION_FAILED")
            );
        }
    }
}