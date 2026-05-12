package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.WorkflowRequest;
import com.todayholding.sirh.dto.request.WorkflowStepRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.WorkflowResponse;
import com.todayholding.sirh.dto.response.WorkflowStepResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.WorkflowService;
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
@RequestMapping("/api/workflows")
@Tag(name = "Workflows", description = "Endpoints pour la gestion des workflows")
public class WorkflowController {
    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un workflow", description = "Crée un nouveau workflow")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<WorkflowResponse>> createWorkflow(
            @Valid @RequestBody WorkflowRequest workflowRequest,
            HttpServletRequest request) {
        try {
            WorkflowResponse response = workflowService.createWorkflow(workflowRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_WORKFLOW",
                    "Workflow",
                    response.getId(),
                    null,
                    "Workflow créé: " + response.getName() + " pour l'entité " + response.getEntityType(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Workflow créé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création du workflow: " + e.getMessage(), "WORKFLOW_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les workflows", description = "Récupère la liste de tous les workflows avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<WorkflowResponse>>> getAllWorkflows(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<WorkflowResponse> workflows = workflowService.getAllWorkflows(entityType, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_WORKFLOWS",
                    "Workflow",
                    null,
                    null,
                    "Liste des workflows" + (entityType != null ? " pour l'entité " + entityType : "") + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des workflows récupérée avec succès", workflows));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des workflows: " + e.getMessage(), "WORKFLOW_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un workflow par ID", description = "Récupère les détails d'un workflow spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<WorkflowResponse>> getWorkflowById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return workflowService.getWorkflowById(id)
                    .map(workflow -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_WORKFLOW",
                                "Workflow",
                                workflow.getId(),
                                null,
                                "Workflow consulté: " + workflow.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Workflow trouvé", workflow));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du workflow: " + e.getMessage(), "WORKFLOW_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un workflow par type d'entité", description = "Récupère un workflow pour un type d'entité spécifique")
    @GetMapping("/entity/{entityType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<WorkflowResponse>> getWorkflowByEntityType(@PathVariable String entityType, HttpServletRequest request) {
        try {
            return workflowService.getWorkflowByEntityType(entityType)
                    .map(workflow -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_WORKFLOW_BY_ENTITY",
                                "Workflow",
                                workflow.getId(),
                                null,
                                "Workflow pour l'entité " + entityType + " consulté",
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Workflow trouvé", workflow));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du workflow: " + e.getMessage(), "WORKFLOW_BY_ENTITY_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un workflow", description = "Met à jour un workflow existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<WorkflowResponse>> updateWorkflow(
            @PathVariable Long id,
            @Valid @RequestBody WorkflowRequest workflowRequest,
            HttpServletRequest request) {
        try {
            WorkflowResponse response = workflowService.updateWorkflow(id, workflowRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_WORKFLOW",
                    "Workflow",
                    response.getId(),
                    null,
                    "Workflow mis à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Workflow mis à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour du workflow: " + e.getMessage(), "WORKFLOW_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un workflow", description = "Supprime un workflow")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteWorkflow(@PathVariable Long id, HttpServletRequest request) {
        try {
            WorkflowResponse workflow = workflowService.getWorkflowById(id)
                    .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

            workflowService.deleteWorkflow(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_WORKFLOW",
                    "Workflow",
                    id,
                    null,
                    "Workflow supprimé: " + workflow.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Workflow supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du workflow: " + e.getMessage(), "WORKFLOW_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Ajouter une étape à un workflow", description = "Ajoute une nouvelle étape à un workflow existant")
    @PostMapping("/{workflowId}/steps")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<WorkflowStepResponse>> addStepToWorkflow(
            @PathVariable Long workflowId,
            @Valid @RequestBody WorkflowStepRequest stepRequest,
            HttpServletRequest request) {
        try {
            WorkflowStepResponse response = workflowService.addStepToWorkflow(workflowId, stepRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ADD_WORKFLOW_STEP",
                    "WorkflowStep",
                    response.getId(),
                    null,
                    "Étape ajoutée au workflow " + workflowId + ": " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Étape ajoutée au workflow avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'ajout de l'étape au workflow: " + e.getMessage(), "WORKFLOW_STEP_ADD_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour une étape de workflow", description = "Met à jour une étape de workflow existante")
    @PutMapping("/steps/{stepId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<WorkflowStepResponse>> updateWorkflowStep(
            @PathVariable Long stepId,
            @Valid @RequestBody WorkflowStepRequest stepRequest,
            HttpServletRequest request) {
        try {
            WorkflowStepResponse response = workflowService.updateWorkflowStep(stepId, stepRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_WORKFLOW_STEP",
                    "WorkflowStep",
                    response.getId(),
                    null,
                    "Étape de workflow mise à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Étape de workflow mise à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de l'étape de workflow: " + e.getMessage(), "WORKFLOW_STEP_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer une étape de workflow", description = "Supprime une étape d'un workflow")
    @DeleteMapping("/steps/{stepId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteWorkflowStep(@PathVariable Long stepId, HttpServletRequest request) {
        try {
            WorkflowStepResponse step = workflowService.getWorkflowStepById(stepId)
                    .orElseThrow(() -> new RuntimeException("Étape de workflow non trouvée"));

            workflowService.deleteWorkflowStep(stepId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_WORKFLOW_STEP",
                    "WorkflowStep",
                    stepId,
                    null,
                    "Étape de workflow supprimée: " + step.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Étape de workflow supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de l'étape de workflow: " + e.getMessage(), "WORKFLOW_STEP_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les étapes d'un workflow", description = "Récupère la liste des étapes d'un workflow spécifique")
    @GetMapping("/{workflowId}/steps")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<List<WorkflowStepResponse>>> getWorkflowSteps(
            @PathVariable Long workflowId,
            HttpServletRequest request) {
        try {
            List<WorkflowStepResponse> steps = workflowService.getWorkflowSteps(workflowId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_WORKFLOW_STEPS",
                    "WorkflowStep",
                    null,
                    null,
                    "Liste des étapes du workflow " + workflowId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Étapes du workflow récupérées avec succès", steps));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des étapes du workflow: " + e.getMessage(), "WORKFLOW_STEPS_FAILED")
            );
        }
    }

    @Operation(summary = "Exécuter une étape de workflow", description = "Exécute une étape de workflow pour une entité donnée")
    @PostMapping("/{workflowId}/execute-step")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> executeWorkflowStep(
            @PathVariable Long workflowId,
            @RequestParam Long entityId,
            @RequestParam String action,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Map<String, Object> result = workflowService.executeWorkflowStep(workflowId, entityId, action, username);

            auditLogService.logAction(
                    username,
                    "EXECUTE_WORKFLOW_STEP",
                    "Workflow",
                    workflowId,
                    null,
                    "Étape de workflow exécutée pour l'entité " + entityId + " avec l'action " + action,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Étape de workflow exécutée avec succès", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'exécution de l'étape de workflow: " + e.getMessage(), "WORKFLOW_STEP_EXECUTION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer l'état du workflow pour une entité", description = "Récupère l'état actuel du workflow pour une entité spécifique")
    @GetMapping("/{workflowId}/entity/{entityId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWorkflowStatus(
            @PathVariable Long workflowId,
            @PathVariable Long entityId,
            HttpServletRequest request) {
        try {
            Map<String, Object> status = workflowService.getWorkflowStatus(workflowId, entityId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_WORKFLOW_STATUS",
                    "Workflow",
                    workflowId,
                    null,
                    "Statut du workflow pour l'entité " + entityId + " récupéré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statut du workflow récupéré avec succès", status));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du statut du workflow: " + e.getMessage(), "WORKFLOW_STATUS_FAILED")
            );
        }
    }
}
