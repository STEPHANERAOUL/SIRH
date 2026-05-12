package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.LeavePolicyRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.LeavePolicyResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.LeavePolicyService;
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

@RestController
@RequestMapping("/api/leave-policies")
@Tag(name = "Politiques de Congés", description = "Endpoints pour la gestion des politiques de congés")
public class LeavePolicyController {
    @Autowired
    private LeavePolicyService leavePolicyService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer une politique de congés", description = "Crée une nouvelle politique de congés")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<LeavePolicyResponse>> createLeavePolicy(
            @Valid @RequestBody LeavePolicyRequest leavePolicyRequest,
            HttpServletRequest request) {
        try {
            LeavePolicyResponse response = leavePolicyService.createLeavePolicy(leavePolicyRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_LEAVE_POLICY",
                    "LeavePolicy",
                    response.getId(),
                    null,
                    "Politique de congés créée: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Politique de congés créée avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de la politique de congés: " + e.getMessage(), "LEAVE_POLICY_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les politiques de congés", description = "Récupère la liste de toutes les politiques de congés")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeavePolicyResponse>>> getAllLeavePolicies(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeavePolicyResponse> policies = leavePolicyService.getAllLeavePolicies(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_LEAVE_POLICIES",
                    "LeavePolicy",
                    null,
                    null,
                    "Liste des politiques de congés récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des politiques de congés récupérée avec succès", policies));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des politiques de congés: " + e.getMessage(), "LEAVE_POLICY_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une politique de congés par ID", description = "Récupère les détails d'une politique de congés spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<LeavePolicyResponse>> getLeavePolicyById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return leavePolicyService.getLeavePolicyById(id)
                    .map(policy -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_LEAVE_POLICY",
                                "LeavePolicy",
                                policy.getId(),
                                null,
                                "Politique de congés consultée: " + policy.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Politique de congés trouvée", policy));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la politique de congés: " + e.getMessage(), "LEAVE_POLICY_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une politique de congés par type", description = "Récupère une politique de congés par type de congé")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<LeavePolicyResponse>> getLeavePolicyByType(@PathVariable String type, HttpServletRequest request) {
        try {
            return leavePolicyService.getLeavePolicyByType(type)
                    .map(policy -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_LEAVE_POLICY_BY_TYPE",
                                "LeavePolicy",
                                policy.getId(),
                                null,
                                "Politique de congés de type " + type + " consultée",
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Politique de congés trouvée", policy));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la politique de congés: " + e.getMessage(), "LEAVE_POLICY_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour une politique de congés", description = "Met à jour une politique de congés existante")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<LeavePolicyResponse>> updateLeavePolicy(
            @PathVariable Long id,
            @Valid @RequestBody LeavePolicyRequest leavePolicyRequest,
            HttpServletRequest request) {
        try {
            LeavePolicyResponse response = leavePolicyService.updateLeavePolicy(id, leavePolicyRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_LEAVE_POLICY",
                    "LeavePolicy",
                    response.getId(),
                    null,
                    "Politique de congés mise à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Politique de congés mise à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de la politique de congés: " + e.getMessage(), "LEAVE_POLICY_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer une politique de congés", description = "Supprime une politique de congés")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteLeavePolicy(@PathVariable Long id, HttpServletRequest request) {
        try {
            leavePolicyService.deleteLeavePolicy(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_LEAVE_POLICY",
                    "LeavePolicy",
                    id,
                    null,
                    "Politique de congés supprimée avec l'ID: " + id,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Politique de congés supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de la politique de congés: " + e.getMessage(), "LEAVE_POLICY_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des politiques de congés", description = "Recherche des politiques de congés par nom ou description")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeavePolicyResponse>>> searchLeavePolicies(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeavePolicyResponse> policies = leavePolicyService.searchLeavePolicies(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_LEAVE_POLICIES",
                    "LeavePolicy",
                    null,
                    null,
                    "Recherche de politiques de congés avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", policies));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de politiques de congés: " + e.getMessage(), "LEAVE_POLICY_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les politiques de congés actives", description = "Récupère la liste des politiques de congés actives")
    @GetMapping("/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<LeavePolicyResponse>>> getActiveLeavePolicies(HttpServletRequest request) {
        try {
            List<LeavePolicyResponse> policies = leavePolicyService.getActiveLeavePolicies();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_ACTIVE_LEAVE_POLICIES",
                    "LeavePolicy",
                    null,
                    null,
                    "Liste des politiques de congés actives récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Politiques de congés actives récupérées avec succès", policies));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des politiques de congés actives: " + e.getMessage(), "ACTIVE_LEAVE_POLICIES_FAILED")
            );
        }
    }
}