package com.todayholding.sirh.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Requête pour filtrer les données d'un tableau de bord.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardFilterRequest {
    private LocalDate startDate;
    private LocalDate endDate;

    private List<Long> departmentIds;
    private List<Long> employeeIds;

    private List<String> employeeStatuses;
    private List<String> contractTypes;
    private List<String> contractStatuses;

    private List<String> leaveTypes;
    private List<String> leaveStatuses;

    private String groupBy; // department, position, status, etc.

    private boolean includeInactive = false;

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 10;

    @Builder.Default
    private String sortBy = "createdAt";

    @Builder.Default
    private String sortDirection = "DESC";
}
