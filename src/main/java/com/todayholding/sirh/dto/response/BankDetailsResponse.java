package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDetailsResponse {
    private Long id;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private String bankName;
    private String bankCode;
    private String accountNumber;
    private String iban;
    private String swiftBic;
    private String accountHolderName;
    private String accountType; // COURANT, ÉPARGNE, ENTREPRISE
    private boolean isPrimary;
    private String description;
    private String countryCode;
    private String currency;
    private boolean isActive;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}