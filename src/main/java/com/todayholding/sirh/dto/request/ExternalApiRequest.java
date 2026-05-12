package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalApiRequest {
    @NotBlank(message = "Le nom de l'API est requis")
    private String apiName; // Ex: "ERP", "BANK", "SSO"

    @NotBlank(message = "L'endpoint est requis")
    private String endpoint; // Ex: "/api/employees"

    @NotBlank(message = "La méthode HTTP est requise")
    private String method; // GET, POST, PUT, DELETE, PATCH

    private Map<String, Object> headers; // En-têtes HTTP

    private Map<String, Object> queryParams; // Paramètres de requête

    private Map<String, Object> data; // Corps de la requête (pour POST, PUT, etc.)

    @NotNull(message = "Le timeout est requis")
    private int timeout = 5000; // Timeout en millisecondes

    private boolean retryOnFailure = true; // Réessayer en cas d'échec

    private int maxRetries = 3; // Nombre maximal de tentatives
}