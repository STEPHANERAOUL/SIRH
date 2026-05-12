package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Réponse détaillée pour un département.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentResponse {
    private Long id;
    private String name;
    private String description;
    private String costCenter;
    private String budgetCode;
    private String location;
    private String countryCode;
    private String city;
    private String address;
    private String phoneCode;
    private String phone;
    private String email;
    private String status;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private Long parentId;
    private String parentName;
    private int level;
    private String fullPath;
    private int employeeCount;
    private Long headOfDepartmentId;
    private String headOfDepartmentName;
    private String headOfDepartmentEmail;
    private List<DepartmentResponse> subDepartments;
}