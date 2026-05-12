package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.WorkflowInstance;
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
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {

    // Trouver les instances de workflow par workflow
    List<WorkflowInstance> findByWorkflowId(Long workflowId);

    // Trouver les instances de workflow par entité
    List<WorkflowInstance> findByEntityId(Long entityId);

    // Trouver les instances de workflow par workflow et entité
    Optional<WorkflowInstance> findByWorkflowIdAndEntityId(Long workflowId, Long entityId);

    // Trouver les instances de workflow par statut
    List<WorkflowInstance> findByStatus(String status);

    // Trouver les instances de workflow par workflow et statut
    List<WorkflowInstance> findByWorkflowIdAndStatus(Long workflowId, String status);

    // Trouver les instances de workflow en cours
    List<WorkflowInstance> findByStatusIn(List<String> statuses);

    // Trouver les instances de workflow par date de création
    List<WorkflowInstance> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les instances de workflow avec pagination
    Page<WorkflowInstance> findByWorkflowId(Long workflowId, Pageable pageable);

    // Trouver les instances de workflow par entité et workflow
    Page<WorkflowInstance> findByEntityIdAndWorkflowId(Long entityId, Long workflowId, Pageable pageable);

    // Compter les instances de workflow par statut
    @Query("SELECT w.status, COUNT(w) as count FROM WorkflowInstance w GROUP BY w.status")
    List<Object[]> countWorkflowInstancesByStatus();

    // Compter les instances de workflow par workflow
    @Query("SELECT w.workflowId, COUNT(w) as count FROM WorkflowInstance w GROUP BY w.workflowId")
    List<Object[]> countWorkflowInstancesByWorkflow();

    // Trouver les instances de workflow terminées
    List<WorkflowInstance> findByStatusAndCompletedAtIsNotNull(String status);

    // Trouver les instances de workflow en retard
    @Query("SELECT w FROM WorkflowInstance w WHERE w.status = 'IN_PROGRESS' AND w.createdAt < :threshold")
    List<WorkflowInstance> findStaleWorkflowInstances(@Param("threshold") LocalDateTime threshold);
}
