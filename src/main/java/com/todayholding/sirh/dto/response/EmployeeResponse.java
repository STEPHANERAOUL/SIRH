package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.Employee;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse détaillée pour un employé.
 * Inclut toutes les informations HR pertinentes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {
    private Long id;
    private String matricule;
    private String firstName;
    private String lastName;
    private LocalDate dob;
    private String contact;
    private String address;
    private String service;
    private String position;
    private LocalDate hireDate;
    private String status;
    private String direction;
    private Long departmentId;
    private String department;
    private Long userId;
    private String username;
    private String email;
    private String gender;
    private String maritalStatus;
    private String nationality;
    private String identityNumber;
    private LocalDate identityExpiryDate;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String bloodGroup;
    private String profilePictureUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ContractResponse> contracts;
    private List<LeaveBalanceResponse> leaveBalances;
    private BankDetailsResponse primaryBankDetails;
    private List<DocumentResponse> documents;
}
