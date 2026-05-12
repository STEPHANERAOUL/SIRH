package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_steps")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(nullable = false)
    private int stepOrder;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(name = "role_required", length = 50)
    private String roleRequired;

    @Column(name = "permission_required", length = 100)
    private String permissionRequired;

    @Column(name = "action_required", length = 100)
    private String actionRequired; // APPROVE, REJECT, REVIEW, etc.

    @Column(name = "is_automatic")
    private boolean isAutomatic = false;

    @Column(name = "automatic_condition", length = 500)
    private String automaticCondition;

    @Column(name = "condition_expression", length = 500)
    private String conditionExpression;

    @Column(name = "notification_template_id")
    private Long notificationTemplateId;

    @Column(name = "next_step_on_approve")
    private Integer nextStepOnApprove;

    @Column(name = "next_step_on_reject")
    private Integer nextStepOnReject;

    @Column(name = "is_optional")
    private boolean isOptional = false;

    @Column(name = "timeout_hours")
    private Integer timeoutHours;

    @Column(name = "escalation_role", length = 50)
    private String escalationRole;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}