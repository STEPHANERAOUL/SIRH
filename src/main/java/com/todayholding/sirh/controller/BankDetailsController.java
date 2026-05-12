package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.BankDetailsRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.BankDetailsResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.BankDetailsService;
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
@RequestMapping("/api/bank-details")
@Tag(name = "Coordonnées Bancaires", description = "Endpoints pour la gestion des coordonnées bancaires")
public class BankDetailsController {
    @Autowired
    private BankDetailsService bankDetailsService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer des coordonnées bancaires", description = "Crée de nouvelles coordonnées bancaires pour un employé")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<BankDetailsResponse>> createBankDetails(
            @Valid @RequestBody BankDetailsRequest bankDetailsRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            BankDetailsResponse response = bankDetailsService.createBankDetails(bankDetailsRequest, username);

            auditLogService.logAction(
                    username,
                    "CREATE_BANK_DETAILS",
                    "BankDetails",
                    response.getId(),
                    null,
                    "Coordonnées bancaires créées pour l'employé " + response.getEmployeeId(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires créées avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création des coordonnées bancaires: " + e.getMessage(), "BANK_DETAILS_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les coordonnées bancaires", description = "Récupère la liste de toutes les coordonnées bancaires")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<BankDetailsResponse>>> getAllBankDetails(HttpServletRequest request) {
        try {
            List<BankDetailsResponse> bankDetails = bankDetailsService.getAllBankDetails();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_BANK_DETAILS",
                    "BankDetails",
                    null,
                    null,
                    "Liste des coordonnées bancaires récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des coordonnées bancaires récupérée avec succès", bankDetails));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des coordonnées bancaires: " + e.getMessage(), "BANK_DETAILS_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les coordonnées bancaires par ID", description = "Récupère les détails de coordonnées bancaires spécifiques")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<BankDetailsResponse>> getBankDetailsById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return bankDetailsService.getBankDetailsById(id)
                    .map(bankDetails -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_BANK_DETAILS",
                                "BankDetails",
                                bankDetails.getId(),
                                null,
                                "Coordonnées bancaires consultées: " + bankDetails.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires trouvées", bankDetails));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des coordonnées bancaires: " + e.getMessage(), "BANK_DETAILS_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les coordonnées bancaires par employé", description = "Récupère les coordonnées bancaires pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<BankDetailsResponse>>> getBankDetailsByEmployee(
            @PathVariable Long employeeId,
            HttpServletRequest request) {
        try {
            List<BankDetailsResponse> bankDetails = bankDetailsService.getBankDetailsByEmployee(employeeId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_BANK_DETAILS_BY_EMPLOYEE",
                    "BankDetails",
                    null,
                    null,
                    "Coordonnées bancaires de l'employé " + employeeId + " récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires de l'employé récupérées avec succès", bankDetails));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des coordonnées bancaires de l'employé: " + e.getMessage(), "BANK_DETAILS_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les coordonnées bancaires principales d'un employé", description = "Récupère les coordonnées bancaires principales pour un employé spécifique")
    @GetMapping("/employee/{employeeId}/primary")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<BankDetailsResponse>> getPrimaryBankDetailsByEmployee(
            @PathVariable Long employeeId,
            HttpServletRequest request) {
        try {
            return bankDetailsService.getPrimaryBankDetailsByEmployee(employeeId)
                    .map(bankDetails -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_PRIMARY_BANK_DETAILS",
                                "BankDetails",
                                bankDetails.getId(),
                                null,
                                "Coordonnées bancaires principales de l'employé " + employeeId + " récupérées",
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires principales trouvées", bankDetails));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des coordonnées bancaires principales: " + e.getMessage(), "PRIMARY_BANK_DETAILS_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour des coordonnées bancaires", description = "Met à jour des coordonnées bancaires existantes")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<BankDetailsResponse>> updateBankDetails(
            @PathVariable Long id,
            @Valid @RequestBody BankDetailsRequest bankDetailsRequest,
            HttpServletRequest request) {
        try {
            BankDetailsResponse response = bankDetailsService.updateBankDetails(id, bankDetailsRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_BANK_DETAILS",
                    "BankDetails",
                    response.getId(),
                    null,
                    "Coordonnées bancaires mises à jour: " + response.getId(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires mises à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour des coordonnées bancaires: " + e.getMessage(), "BANK_DETAILS_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer des coordonnées bancaires", description = "Supprime des coordonnées bancaires")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Void>> deleteBankDetails(@PathVariable Long id, HttpServletRequest request) {
        try {
            BankDetailsResponse bankDetails = bankDetailsService.getBankDetailsById(id)
                    .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

            bankDetailsService.deleteBankDetails(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_BANK_DETAILS",
                    "BankDetails",
                    id,
                    null,
                    "Coordonnées bancaires supprimées: " + bankDetails.getId(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires supprimées avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression des coordonnées bancaires: " + e.getMessage(), "BANK_DETAILS_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Définir des coordonnées bancaires comme principales", description = "Définir des coordonnées bancaires comme principales pour un employé")
    @PostMapping("/{id}/set-primary")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<BankDetailsResponse>> setPrimaryBankDetails(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            BankDetailsResponse response = bankDetailsService.setPrimaryBankDetails(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SET_PRIMARY_BANK_DETAILS",
                    "BankDetails",
                    response.getId(),
                    null,
                    "Coordonnées bancaires définies comme principales: " + response.getId(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Coordonnées bancaires définies comme principales avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la définition des coordonnées bancaires comme principales: " + e.getMessage(), "SET_PRIMARY_BANK_DETAILS_FAILED")
            );
        }
    }
}