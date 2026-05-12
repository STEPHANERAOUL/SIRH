package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Réponse simplifiée pour les listes d'employés.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeSummaryResponse {
    private Long id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String position;
    private String department;
    private String departmentId;
    private String direction;
    private LocalDate hireDate;
    private String status;
    private String email;
    private String phone;
    private String profilePictureUrl;
}