package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Réponse pour une politique de congés.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeavePolicyResponse {
    private Long id;
    private String name;
    private String description;
    private LeaveType leaveType;
    private int defaultDays;
    private int maxDays;
    private int minServiceDays;
    private double accrualRate;
    private String accrualFrequency;
    private boolean carryOverAllowed;
    private int maxCarryOver;
    private boolean requiresApproval;
    private boolean requiresDocument;
    private Long applicableToDepartmentId;
    private String applicableToDepartmentName;
    private String applicableToPosition;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private boolean isActive;
}