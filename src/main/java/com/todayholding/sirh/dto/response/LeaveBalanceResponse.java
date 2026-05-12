package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Réponse pour les soldes de congés d'un employé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceResponse {
    private Long id;
    private LeaveType leaveType;
    private double balance;
    private double accrued;
    private double used;
    private double carriedOver;
    private int year;
    private LocalDate lastUpdated;
    private double available;
    private String policyName;
    private int defaultDays;
    private int maxDays;
}