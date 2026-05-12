package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse pour une étape de workflow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStepResponse {
    private Long id;
    private int stepOrder;
    private String name;
    private String description;
    private String roleRequired;
    private String permissionRequired;
    private String actionRequired; // APPROVE, REJECT, REVIEW, etc.
    private boolean isAutomatic;
    private String automaticCondition;
    private String conditionExpression;
    private Long notificationTemplateId;
    private String notificationTemplateName;
    private Integer nextStepOnApprove;
    private Integer nextStepOnReject;
    private boolean isOptional;
    private Integer timeoutHours;
    private String escalationRole;
    private LocalDateTime createdAt;
}