package com.todayholding.sirh.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Réponse d'erreur détaillée pour les exceptions.
 * Inclut :
 * - Code HTTP
 * - Code d'erreur interne
 * - Message d'erreur
 * - Détails de l'erreur
 * - Chemin de la requête
 * - Timestamp
 * - Erreurs de validation (si applicable)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private int status;
    private String errorCode;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private List<String> validationErrors;
    private Map<String, Object> details;
    private String stackTrace; // À utiliser uniquement en développement

    public ErrorResponse(int status, String errorCode, String message, String path) {
        this.status = status;
        this.errorCode = errorCode;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }
}
