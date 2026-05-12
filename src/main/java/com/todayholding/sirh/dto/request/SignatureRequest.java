package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignatureRequest {
    @NotBlank(message = "Le type de document est requis")
    @Size(max = 50, message = "Le type de document ne doit pas dépasser 50 caractères")
    private String documentType; // Ex: "CONTRACT", "LEAVE_REQUEST", "PAYROLL"

    @NotNull(message = "L'ID du document est requis")
    private Long documentId;

    @NotBlank(message = "La raison de la signature est requise")
    @Size(max = 255, message = "La raison ne doit pas dépasser 255 caractères")
    private String reason;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "Le type de signature est requis")
    private String signatureType = "ELECTRONIC"; // ELECTRONIC, IMAGE, DIGITAL

    private String certificateId; // ID du certificat de signature (optionnel)
}
