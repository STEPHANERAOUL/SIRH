package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour les opérations d'intégration (ERP, SSO, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationRequest {
    @NotBlank(message = "Le type d'intégration est requis")
    @Pattern(regexp = "^(ERP|SSO|PAYROLL|HR)$", message = "Le type doit être ERP, SSO, PAYROLL ou HR")
    private String integrationType;

    @NotBlank(message = "L'action est requise")
    @Pattern(regexp = "^(SYNC|AUTHENTICATE|IMPORT|EXPORT|VALIDATE)$",
            message = "L'action doit être SYNC, AUTHENTICATE, IMPORT, EXPORT ou VALIDATE")
    private String action;

    private Long entityId; // ID de l'entité à synchroniser (employé, contrat, etc.)

    @Size(max = 255, message = "Le token ne doit pas dépasser 255 caractères")
    private String token;

    @Size(max = 255, message = "Le fournisseur ne doit pas dépasser 255 caractères")
    private String provider; // google, microsoft, sap, etc.

    @Size(max = 500, message = "Les données supplémentaires ne doivent pas dépasser 500 caractères")
    private String additionalData;

    private boolean forceSync = false;
}
