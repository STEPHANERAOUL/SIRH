package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.ContractStatus;
import com.todayholding.sirh.model.ContractType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Résumé d'un contrat pour les listes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractSummaryResponse {
    private Long id;
    private String contractNumber;
    private ContractType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private double salary;
    private ContractStatus status;
    private boolean isActive;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
}




