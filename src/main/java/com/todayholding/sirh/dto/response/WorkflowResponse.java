package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse détaillée pour un workflow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowResponse {
    private Long id;
    private String name;
    private String description;
    private String entityType; // LEAVE, CONTRACT, EXPENSE, etc.
    private boolean isActive;
    private boolean isSystem;
    private String initialStatus;
    private String finalStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private List<WorkflowStepResponse> steps;
}
