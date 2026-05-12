package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.WorkflowRequest;
import com.todayholding.sirh.dto.request.WorkflowStepRequest;
import com.todayholding.sirh.dto.response.WorkflowResponse;
import com.todayholding.sirh.dto.response.WorkflowStepResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkflowService {

    @Autowired
    private WorkflowRepository workflowRepository;

    @Autowired
    private WorkflowStepRepository workflowStepRepository;

    @Autowired
    private WorkflowInstanceRepository workflowInstanceRepository;

    @Autowired
    private WorkflowStepInstanceRepository workflowStepInstanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Créer un workflow.
     */
    @Transactional
    public WorkflowResponse createWorkflow(WorkflowRequest workflowRequest) {
        Workflow workflow = Workflow.builder()
                .name(workflowRequest.getName())
                .description(workflowRequest.getDescription())
                .entityType(workflowRequest.getEntityType())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        Workflow savedWorkflow = workflowRepository.save(workflow);

        // Ajouter les étapes si elles sont fournies
        if (workflowRequest.getSteps() != null && !workflowRequest.getSteps().isEmpty()) {
            List<WorkflowStep> steps = workflowRequest.getSteps().stream()
                    .map(stepRequest -> {
                        WorkflowStep step = WorkflowStep.builder()
                                .name(stepRequest.getName())
                                .description(stepRequest.getDescription())
                                .stepOrder(stepRequest.getStepOrder())
                                .action(stepRequest.getAction())
                                .requiredRole(stepRequest.getRequiredRole())
                                .isRequired(stepRequest.isRequired())
                                .workflow(savedWorkflow)
                                .build();
                        return step;
                    })
                    .collect(Collectors.toList());
            workflowStepRepository.saveAll(steps);
        }

        return mapToWorkflowResponse(savedWorkflow);
    }

    /**
     * Récupérer tous les workflows.
     */
    public Page<WorkflowResponse> getAllWorkflows(String entityType, Pageable pageable) {
        Page<Workflow> workflows;
        if (entityType != null) {
            workflows = workflowRepository.findByEntityType(entityType, pageable);
        } else {
            workflows = workflowRepository.findAll(pageable);
        }

        return workflows.map(this::mapToWorkflowResponse);
    }

    /**
     * Récupérer un workflow par son ID.
     */
    public Optional<WorkflowResponse> getWorkflowById(Long id) {
        return workflowRepository.findById(id)
                .map(this::mapToWorkflowResponse);
    }

    /**
     * Récupérer un workflow par type d'entité.
     */
    public Optional<WorkflowResponse> getWorkflowByEntityType(String entityType) {
        return workflowRepository.findByEntityType(entityType)
                .map(this::mapToWorkflowResponse);
    }

    /**
     * Mettre à jour un workflow.
     */
    @Transactional
    public WorkflowResponse updateWorkflow(Long id, WorkflowRequest workflowRequest) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

        workflow.setName(workflowRequest.getName());
        workflow.setDescription(workflowRequest.getDescription());
        workflow.setEntityType(workflowRequest.getEntityType());
        workflow.setUpdatedAt(LocalDateTime.now());
        workflow.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Workflow updatedWorkflow = workflowRepository.save(workflow);

        // Mettre à jour les étapes si elles sont fournies
        if (workflowRequest.getSteps() != null && !workflowRequest.getSteps().isEmpty()) {
            // Supprimer les anciennes étapes
            workflowStepRepository.deleteByWorkflowId(id);

            // Ajouter les nouvelles étapes
            List<WorkflowStep> steps = workflowRequest.getSteps().stream()
                    .map(stepRequest -> {
                        WorkflowStep step = WorkflowStep.builder()
                                .name(stepRequest.getName())
                                .description(stepRequest.getDescription())
                                .stepOrder(stepRequest.getStepOrder())
                                .action(stepRequest.getAction())
                                .requiredRole(stepRequest.getRequiredRole())
                                .isRequired(stepRequest.isRequired())
                                .workflow(updatedWorkflow)
                                .build();
                        return step;
                    })
                    .collect(Collectors.toList());
            workflowStepRepository.saveAll(steps);
        }

        return mapToWorkflowResponse(updatedWorkflow);
    }

    /**
     * Supprimer un workflow.
     */
    @Transactional
    public void deleteWorkflow(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

        // Supprimer les étapes associées
        workflowStepRepository.deleteByWorkflowId(id);

        // Supprimer les instances de workflow associées
        workflowInstanceRepository.deleteByWorkflowId(id);

        workflowRepository.delete(workflow);
    }

    /**
     * Ajouter une étape à un workflow.
     */
    @Transactional
    public WorkflowStepResponse addStepToWorkflow(Long workflowId, WorkflowStepRequest stepRequest) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

        // Vérifier que l'ordre de l'étape est unique
        if (workflowStepRepository.existsByWorkflowIdAndStepOrder(workflowId, stepRequest.getStepOrder())) {
            throw new RuntimeException("Une étape avec cet ordre existe déjà dans ce workflow");
        }

        WorkflowStep step = WorkflowStep.builder()
                .name(stepRequest.getName())
                .description(stepRequest.getDescription())
                .stepOrder(stepRequest.getStepOrder())
                .action(stepRequest.getAction())
                .requiredRole(stepRequest.getRequiredRole())
                .isRequired(stepRequest.isRequired())
                .workflow(workflow)
                .build();

        WorkflowStep savedStep = workflowStepRepository.save(step);

        return mapToWorkflowStepResponse(savedStep);
    }

    /**
     * Mettre à jour une étape de workflow.
     */
    @Transactional
    public WorkflowStepResponse updateWorkflowStep(Long stepId, WorkflowStepRequest stepRequest) {
        WorkflowStep step = workflowStepRepository.findById(stepId)
                .orElseThrow(() -> new RuntimeException("Étape de workflow non trouvée"));

        // Vérifier que l'ordre de l'étape est unique dans le workflow
        if (workflowStepRepository.existsByWorkflowIdAndStepOrderAndIdNot(
                step.getWorkflow().getId(), stepRequest.getStepOrder(), stepId)) {
            throw new RuntimeException("Une étape avec cet ordre existe déjà dans ce workflow");
        }

        step.setName(stepRequest.getName());
        step.setDescription(stepRequest.getDescription());
        step.setStepOrder(stepRequest.getStepOrder());
        step.setAction(stepRequest.getAction());
        step.setRequiredRole(stepRequest.getRequiredRole());
        step.setIsRequired(stepRequest.isRequired());

        WorkflowStep updatedStep = workflowStepRepository.save(step);

        return mapToWorkflowStepResponse(updatedStep);
    }

    /**
     * Supprimer une étape de workflow.
     */
    @Transactional
    public void deleteWorkflowStep(Long stepId) {
        WorkflowStep step = workflowStepRepository.findById(stepId)
                .orElseThrow(() -> new RuntimeException("Étape de workflow non trouvée"));

        workflowStepRepository.delete(step);
    }

    /**
     * Récupérer les étapes d'un workflow.
     */
    public List<WorkflowStepResponse> getWorkflowSteps(Long workflowId) {
        return workflowStepRepository.findByWorkflowIdOrderByStepOrder(workflowId).stream()
                .map(this::mapToWorkflowStepResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer une étape de workflow par son ID.
     */
    public Optional<WorkflowStepResponse> getWorkflowStepById(Long stepId) {
        return workflowStepRepository.findById(stepId)
                .map(this::mapToWorkflowStepResponse);
    }

    /**
     * Exécuter une étape de workflow pour une entité.
     */
    @Transactional
    public Map<String, Object> executeWorkflowStep(Long workflowId, Long entityId, String action, String username) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

        // Récupérer ou créer une instance de workflow pour cette entité
        WorkflowInstance workflowInstance = workflowInstanceRepository
                .findByWorkflowIdAndEntityId(workflowId, entityId)
                .orElseGet(() -> {
                    WorkflowInstance newInstance = WorkflowInstance.builder()
                            .workflow(workflow)
                            .entityId(entityId)
                            .entityType(workflow.getEntityType())
                            .status("IN_PROGRESS")
                            .createdAt(LocalDateTime.now())
                            .createdBy(username)
                            .build();
                    return workflowInstanceRepository.save(newInstance);
                });

        // Récupérer l'étape actuelle
        List<WorkflowStep> steps = workflowStepRepository.findByWorkflowIdOrderByStepOrder(workflowId);
        WorkflowStep currentStep = steps.stream()
                .filter(step -> step.getAction().equals(action))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Action non trouvée dans le workflow"));

        // Vérifier que l'utilisateur a le rôle requis
        if (currentStep.getRequiredRole() != null) {
            boolean hasRole = SecurityUtils.hasRole(currentStep.getRequiredRole());
            if (!hasRole) {
                throw new RuntimeException("L'utilisateur n'a pas le rôle requis pour cette action: " + currentStep.getRequiredRole());
            }
        }

        // Créer une instance de l'étape
        WorkflowStepInstance stepInstance = WorkflowStepInstance.builder()
                .workflowInstance(workflowInstance)
                .workflowStep(currentStep)
                .action(action)
                .executedAt(LocalDateTime.now())
                .executedBy(username)
                .status("COMPLETED")
                .build();

        workflowStepInstanceRepository.save(stepInstance);

        // Mettre à jour le statut de l'instance de workflow
        boolean allStepsCompleted = workflowStepInstanceRepository.countByWorkflowInstanceIdAndStatus(
                workflowInstance.getId(), "COMPLETED") == steps.size();

        if (allStepsCompleted) {
            workflowInstance.setStatus("COMPLETED");
            workflowInstance.setCompletedAt(LocalDateTime.now());
        } else {
            workflowInstance.setStatus("IN_PROGRESS");
        }
        workflowInstanceRepository.save(workflowInstance);

        // Retourner le résultat
        return Map.of(
                "workflowInstanceId", workflowInstance.getId(),
                "currentStep", currentStep.getName(),
                "status", workflowInstance.getStatus(),
                "message", "Étape exécutée avec succès"
        );
    }

    /**
     * Récupérer l'état du workflow pour une entité.
     */
    public Map<String, Object> getWorkflowStatus(Long workflowId, Long entityId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new RuntimeException("Workflow non trouvé"));

        WorkflowInstance workflowInstance = workflowInstanceRepository
                .findByWorkflowIdAndEntityId(workflowId, entityId)
                .orElseThrow(() -> new RuntimeException("Aucune instance de workflow trouvée pour cette entité"));

        List<WorkflowStep> steps = workflowStepRepository.findByWorkflowIdOrderByStepOrder(workflowId);
        List<WorkflowStepInstance> stepInstances = workflowStepInstanceRepository
                .findByWorkflowInstanceIdOrderByExecutedAt(workflowInstance.getId());

        List<Map<String, Object>> stepStatuses = steps.stream()
                .map(step -> {
                    WorkflowStepInstance stepInstance = stepInstances.stream()
                            .filter(instance -> instance.getWorkflowStep().getId().equals(step.getId()))
                            .findFirst()
                            .orElse(null);

                    Map<String, Object> map = new HashMap<>();
                    map.put("stepId", step.getId());
                    map.put("name", step.getName());
                    map.put("action", step.getAction());
                    map.put("stepOrder", step.getStepOrder());
                    map.put("isRequired", step.isRequired());
                    map.put("requiredRole", step.getRequiredRole());
                    map.put("status", stepInstance != null ? stepInstance.getStatus() : "PENDING");
                    map.put("executedAt", stepInstance != null ? stepInstance.getExecutedAt() : null);
                    map.put("executedBy", stepInstance != null ? stepInstance.getExecutedBy() : null);
                    return map;
                })
                .collect(Collectors.toList());

        return Map.of(
                "workflowId", workflow.getId(),
                "workflowName", workflow.getName(),
                "entityId", entityId,
                "entityType", workflow.getEntityType(),
                "status", workflowInstance.getStatus(),
                "createdAt", workflowInstance.getCreatedAt(),
                "completedAt", workflowInstance.getCompletedAt(),
                "steps", stepStatuses
        );
    }

    /**
     * Convertir une entité Workflow en WorkflowResponse.
     */
    private WorkflowResponse mapToWorkflowResponse(Workflow workflow) {
        return WorkflowResponse.builder()
                .id(workflow.getId())
                .name(workflow.getName())
                .description(workflow.getDescription())
                .entityType(workflow.getEntityType())
                .isActive(workflow.isActive())
                .createdAt(workflow.getCreatedAt())
                .createdBy(workflow.getCreatedBy())
                .updatedAt(workflow.getUpdatedAt())
                .updatedBy(workflow.getUpdatedBy())
                .build();
    }

    /**
     * Convertir une entité WorkflowStep en WorkflowStepResponse.
     */
    private WorkflowStepResponse mapToWorkflowStepResponse(WorkflowStep step) {
        return WorkflowStepResponse.builder()
                .id(step.getId())
                .name(step.getName())
                .description(step.getDescription())
                .stepOrder(step.getStepOrder())
                .action(step.getAction())
                .requiredRole(step.getRequiredRole())
                .isRequired(step.isRequired())
                .workflowId(step.getWorkflow().getId())
                .build();
    }
}