package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.WorkflowStepInstance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowStepInstanceRepository extends JpaRepository<WorkflowStepInstance, Long> {

    // Trouver les instances d'étapes par instance de workflow
    List<WorkflowStepInstance> findByWorkflowInstanceId(Long workflowInstanceId);

    // Trouver les instances d'étapes par étape de workflow
    List<WorkflowStepInstance> findByWorkflowStepId(Long workflowStepId);

    // Trouver les instances d'étapes par statut
    List<WorkflowStepInstance> findByStatus(String status);

    // Trouver les instances d'étapes par instance de workflow et statut
    List<WorkflowStepInstance> findByWorkflowInstanceIdAndStatus(Long workflowInstanceId, String status);

    // Compter les instances d'étapes par instance de workflow et statut
    @Query("SELECT w.workflowInstanceId, w.status, COUNT(w) as count FROM WorkflowStepInstance w GROUP BY w.workflowInstanceId, w.status")
    List<Object[]> countWorkflowStepInstancesByWorkflowInstanceAndStatus();

    // Trouver les instances d'étapes par date d'exécution
    List<WorkflowStepInstance> findByExecutedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les instances d'étapes par utilisateur
    List<WorkflowStepInstance> findByExecutedBy(String username);

    // Trouver les instances d'étapes en attente pour un utilisateur
    @Query("SELECT w FROM WorkflowStepInstance w WHERE w.workflowStep.requiredRole IN " +
            "(SELECT r.name FROM Role r JOIN r.users u WHERE u.username = :username) AND w.status = 'PENDING'")
    List<WorkflowStepInstance> findPendingStepInstancesForUser(@Param("username") String username);

    // Trouver les instances d'étapes terminées pour une instance de workflow
    List<WorkflowStepInstance> findByWorkflowInstanceIdAndStatusOrderByExecutedAt(
            Long workflowInstanceId, String status);

    // Compter les instances d'étapes terminées pour une instance de workflow
    @Query("SELECT COUNT(w) FROM WorkflowStepInstance w WHERE w.workflowInstanceId = :workflowInstanceId AND w.status = 'COMPLETED'")
    long countCompletedStepInstancesByWorkflowInstanceId(@Param("workflowInstanceId") Long workflowInstanceId);

    // Trouver la dernière instance d'étape pour une instance de workflow
    Optional<WorkflowStepInstance> findTopByWorkflowInstanceIdOrderByExecutedAtDesc(Long workflowInstanceId);
}