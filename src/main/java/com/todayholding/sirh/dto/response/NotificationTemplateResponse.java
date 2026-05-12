package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse pour un template de notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTemplateResponse {
    private Long id;
    private String name;
    private String eventType; // LEAVE_APPROVAL, CONTRACT_EXPIRY, etc.
    private String channel; // EMAIL, SMS, IN_APP
    private String subject;
    private String template;
    private String description;
    private boolean isActive;
    private String defaultRecipients; // Rôles ou emails par défaut
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}