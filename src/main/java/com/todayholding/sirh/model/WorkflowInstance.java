package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workflow_instances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(name = "workflow_id", insertable = false, updatable = false)
    private Long workflowId;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType; // Ex: "LEAVE", "CONTRACT", "PAYROLL"

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "IN_PROGRESS"; // IN_PROGRESS, COMPLETED, FAILED, CANCELLED

    @Column(name = "current_step_order")
    private Integer currentStepOrder;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // Données supplémentaires en JSON

    // Relation avec les instances d'étapes
    @OneToMany(mappedBy = "workflowInstance", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<WorkflowStepInstance> stepInstances = new ArrayList<>();

    // Méthodes utilitaires
    public void addStepInstance(WorkflowStepInstance stepInstance) {
        stepInstances.add(stepInstance);
        stepInstance.setWorkflowInstance(this);
    }

    public void removeStepInstance(WorkflowStepInstance stepInstance) {
        stepInstances.remove(stepInstance);
        stepInstance.setWorkflowInstance(null);
    }
}