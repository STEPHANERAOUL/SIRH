package com.todayholding.sirh.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Réponse pour les opérations d'intégration (ERP, SSO, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntegrationResponse {
    private boolean success;
    private String message;
    private Map<String, Object> data;
    private String errorDetails;
    private String errorCode;
    private LocalDateTime timestamp;
    private String integrationType; // ERP, SSO, PAYROLL
    private String provider; // google, microsoft, sap, etc.
}



