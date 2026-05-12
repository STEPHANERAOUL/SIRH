package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Workflow;
import com.todayholding.sirh.model.WorkflowStep;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {

    // Méthodes de base
    List<WorkflowStep> findByWorkflowOrderByStepOrderAsc(Workflow workflow);
    List<WorkflowStep> findByWorkflowIdOrderByStepOrderAsc(Long workflowId);
    Optional<WorkflowStep> findByWorkflowIdAndStepOrder(Long workflowId, int stepOrder);
    Optional<WorkflowStep> findFirstByWorkflowIdOrderByStepOrderAsc(Long workflowId);
    List<WorkflowStep> findByWorkflowIdAndIsAutomaticTrue(Long workflowId);

    // Méthodes avec graphes d'entités
    @EntityGraph(attributePaths = {"workflow"})
    Optional<WorkflowStep> findWithWorkflowById(Long id);

    @EntityGraph(attributePaths = {"workflow"})
    List<WorkflowStep> findAllWithWorkflowByWorkflowId(Long workflowId);

    // Méthodes pour les étapes par rôle
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.roleRequired = :role")
    List<WorkflowStep> findByWorkflowIdAndRoleRequired(@Param("workflowId") Long workflowId, @Param("role") String role);

    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.permissionRequired = :permission")
    List<WorkflowStep> findByWorkflowIdAndPermissionRequired(@Param("workflowId") Long workflowId, @Param("permission") String permission);

    // Méthodes pour les étapes automatiques
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.isAutomatic = true ORDER BY ws.stepOrder ASC")
    List<WorkflowStep> findAutomaticStepsByWorkflowId(@Param("workflowId") Long workflowId);

    // Méthodes pour les étapes suivantes
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.stepOrder = :currentStepOrder + 1")
    Optional<WorkflowStep> findNextStep(@Param("workflowId") Long workflowId, @Param("currentStepOrder") int currentStepOrder);

    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.stepOrder > :currentStepOrder ORDER BY ws.stepOrder ASC LIMIT 1")
    Optional<WorkflowStep> findNextStepAfter(@Param("workflowId") Long workflowId, @Param("currentStepOrder") int currentStepOrder);

    // Méthodes pour les étapes précédentes
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.stepOrder = :currentStepOrder - 1")
    Optional<WorkflowStep> findPreviousStep(@Param("workflowId") Long workflowId, @Param("currentStepOrder") int currentStepOrder);

    // Méthodes pour les étapes avec conditions
    @Query("SELECT ws FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId AND ws.conditionExpression IS NOT NULL")
    List<WorkflowStep> findConditionalStepsByWorkflowId(@Param("workflowId") Long workflowId);

    // Méthodes de gestion
    @Modifying
    @Query("DELETE FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId")
    void deleteByWorkflowId(@Param("workflowId") Long workflowId);

    @Modifying
    @Query("DELETE FROM WorkflowStep ws WHERE ws.workflow = :workflow")
    void deleteByWorkflow(@Param("workflow") Workflow workflow);

    @Modifying
    @Query("UPDATE WorkflowStep ws SET ws.stepOrder = ws.stepOrder + 1 WHERE ws.workflow.id = :workflowId AND ws.stepOrder >= :minStepOrder")
    void incrementStepOrders(@Param("workflowId") Long workflowId, @Param("minStepOrder") int minStepOrder);

    @Modifying
    @Query("UPDATE WorkflowStep ws SET ws.stepOrder = ws.stepOrder - 1 WHERE ws.workflow.id = :workflowId AND ws.stepOrder > :maxStepOrder")
    void decrementStepOrders(@Param("workflowId") Long workflowId, @Param("maxStepOrder") int maxStepOrder);

    // Méthodes pour les statistiques
    @Query("SELECT COUNT(ws) FROM WorkflowStep ws WHERE ws.workflow.id = :workflowId")
    long countByWorkflowId(@Param("workflowId") Long workflowId);

    @Query("SELECT ws.workflow.id as workflowId, COUNT(ws) as stepCount FROM WorkflowStep ws GROUP BY ws.workflow.id")
    List<Object[]> countStepsByWorkflow();
}