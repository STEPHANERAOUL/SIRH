package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse détaillée pour une permission.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionResponse {
    private Long id;
    private String name;
    private String description;
    private String category; // EMPLOYEE, CONTRACT, PAYROLL, etc.
    private String resource; // /api/employees, /api/payrolls, etc.
    private String action; // READ, WRITE, DELETE, EXPORT, etc.
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
