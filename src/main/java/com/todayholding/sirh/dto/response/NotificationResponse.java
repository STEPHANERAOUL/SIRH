package com.todayholding.sirh.dto.response;


import com.todayholding.sirh.model.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse détaillée pour une notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private Long id;
    private NotificationType type;
    private String message;
    private boolean isRead;
    private LocalDateTime createdAt;
    private String metadata;
    private Long userId;
    private String username;
    private String userEmail;
    private String channel; // EMAIL, SMS, IN_APP
    private String title;
    private String actionUrl; // URL pour l'action associée
    private String icon; // Icône pour l'interface
    private String color; // Couleur pour l'interface
}