package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Statistiques pour un département (pour les dashboards).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentStatsResponse {
    private Long departmentId;
    private String departmentName;
    private long employeeCount;
    private long activeEmployeeCount;
    private long activeContractCount;
    private long pendingLeavesCount;
    private long approvedLeavesCount;
    private double averageSalary;
    private double totalPayrollThisMonth;
    private long newHiresThisMonth;
    private long terminationsThisMonth;
}