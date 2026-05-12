package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer ou modifier un template de notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplateRequest {
    @NotBlank(message = "Le nom du template est requis")
    @Size(max = 100, message = "Le nom du template ne doit pas dépasser 100 caractères")
    private String name;

    @NotBlank(message = "Le type d'événement est requis")
    @Size(max = 50, message = "Le type d'événement ne doit pas dépasser 50 caractères")
    private String eventType;

    @NotBlank(message = "Le canal est requis")
    @Pattern(regexp = "^(EMAIL|SMS|IN_APP)$", message = "Le canal doit être EMAIL, SMS ou IN_APP")
    private String channel;

    @NotBlank(message = "Le sujet est requis")
    @Size(max = 255, message = "Le sujet ne doit pas dépasser 255 caractères")
    private String subject;

    @NotBlank(message = "Le template est requis")
    private String template;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    private boolean isActive = true;

    @Size(max = 255, message = "Les destinataires par défaut ne doivent pas dépasser 255 caractères")
    private String defaultRecipients;
}