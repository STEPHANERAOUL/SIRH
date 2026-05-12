package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.LeaveStatus;
import com.todayholding.sirh.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse détaillée pour une demande de congé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveResponse {
    private Long id;
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private String reason;
    private LeaveStatus status;
    private LocalDate approvalDate;
    private String approvalComments;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private String employeePosition;
    private String employeeDepartment;
    private Long requesterId;
    private String requesterName;
    private Long approverId;
    private String approverName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int attachmentCount;
    private boolean hasAttachments;
    private List<LeaveAttachmentResponse> attachments;
    private String workflowStatus;
    private int currentWorkflowStep;
}