package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Statistiques sur les employés (pour les dashboards).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeStatsResponse {
    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private long newHiresThisMonth;
    private long terminationsThisMonth;
    private Map<String, Long> byDepartment;
    private Map<String, Long> byPosition;
    private Map<String, Long> byStatus;
    private Map<String, Long> byGender;
    private Map<String, Long> byNationality;
    private double averageAge;
    private double averageTenure; // Ancienneté moyenne en années
}