package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PushNotificationRequest {
    @NotBlank(message = "Le titre est requis")
    private String title;

    @NotBlank(message = "Le message est requis")
    private String message;

    private String body; // Corps détaillé (optionnel)

    private Map<String, String> data; // Données supplémentaires

    @NotNull(message = "L'ID de l'utilisateur ou du groupe est requis")
    private Long userId; // ID de l'utilisateur (pour les notifications individuelles)

    private Long groupId; // ID du groupe (pour les notifications de groupe)

    private String imageUrl; // URL d'une image à afficher

    private String sound = "default"; // Son de la notification

    private String clickAction; // Action à effectuer au clic

    private List<String> tokens; // Tokens de device spécifiques (optionnel)
}