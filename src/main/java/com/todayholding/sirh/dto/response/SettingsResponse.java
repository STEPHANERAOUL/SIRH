package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse pour un paramètre système.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SettingsResponse {
    private Long id;
    private String key;
    private String value;
    private String description;
    private String category; // SYSTEM, HR, PAYROLL, NOTIFICATIONS, etc.
    private boolean isEditable;
    private String dataType; // STRING, NUMBER, BOOLEAN, JSON
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}