package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.LeaveStatus;
import com.todayholding.sirh.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Résumé d'une demande de congé pour les listes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveSummaryResponse {
    private Long id;
    private LeaveType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private LeaveStatus status;
    private String reason;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private Long approverId;
    private String approverName;
    private LocalDate approvalDate;
}