package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_step_instances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStepInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @Column(name = "workflow_instance_id", insertable = false, updatable = false)
    private Long workflowInstanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_step_id", nullable = false)
    private WorkflowStep workflowStep;

    @Column(name = "workflow_step_id", insertable = false, updatable = false)
    private Long workflowStepId;

    @Column(name = "action", nullable = false, length = 50)
    private String action; // Ex: "APPROVE", "REJECT", "REVIEW"

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING"; // PENDING, COMPLETED, FAILED, SKIPPED

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @Column(name = "executed_by", length = 50)
    private String executedBy;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // Données supplémentaires en JSON

    // Relation avec l'instance de workflow (déjà définie ci-dessus)
    // Relation avec l'étape de workflow (déjà définie ci-dessus)
}
