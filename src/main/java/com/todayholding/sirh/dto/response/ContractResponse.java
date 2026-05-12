package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.ContractStatus;
import com.todayholding.sirh.model.ContractType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse détaillée pour un contrat.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractResponse {
    private Long id;
    private String contractNumber;
    private ContractType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private double salary;
    private boolean isActive;
    private ContractStatus status;
    private String clauses;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private String employeePosition;
    private String employeeDepartment;
    private Long signatureDocumentId;
    private String signatureDocumentUrl;
    private LocalDate signedDate;
    private String signedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private List<DocumentResponse> documents;
}