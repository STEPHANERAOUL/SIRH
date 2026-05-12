package com.todayholding.sirh.model;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse détaillée pour un journal d'audit.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {
    private Long id;
    private String action;
    private String entityType;
    private Long entityId;
    private String oldValue;
    private String newValue;
    private LocalDateTime createdAt;
    private String ipAddress;
    private Long userId;
    private String username;
    private String userEmail;
    private String userMatricule;
    private String userFullName;
}