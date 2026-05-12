package com.todayholding.sirh.dto.response;



import com.todayholding.sirh.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Résumé des soldes de congés pour un employé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceSummaryResponse {
    private LeaveType leaveType;
    private double balance;
    private double accrued;
    private double used;
    private double carriedOver;
    private int year;
    private double available;
}