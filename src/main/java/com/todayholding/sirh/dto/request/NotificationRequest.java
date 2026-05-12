package com.todayholding.sirh.dto.request;


import com.itextpdf.text.Annotation;
import com.todayholding.sirh.model.NotificationType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Requête pour créer une notification.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {
    @NotNull(message = "Le type de notification est requis")
    private NotificationType type;

    @NotBlank(message = "Le message est requis")
    @Size(max = 500, message = "Le message ne doit pas dépasser 500 caractères")
    private String message;

    @Size(max = 500, message = "Les métadonnées ne doivent pas dépasser 500 caractères")
    private String metadata;

    @NotEmpty(message = "Au moins un destinataire est requis")
    private List<Long> recipientIds;

    @NotBlank(message = "Le canal est requis")
    @Pattern(regexp = "^(EMAIL|SMS|IN_APP)$", message = "Le canal doit être EMAIL, SMS ou IN_APP")
    private String channel;

    public static Annotation builder() {
        return null;
    }
}
