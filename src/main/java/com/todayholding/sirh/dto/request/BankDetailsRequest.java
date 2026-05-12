package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetailsRequest {

    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    @NotBlank(message = "Le nom de la banque est requis")
    @Size(max = 100, message = "Le nom de la banque ne doit pas dépasser 100 caractères")
    private String bankName;

    @NotBlank(message = "Le code de la banque est requis")
    @Size(max = 50, message = "Le code de la banque ne doit pas dépasser 50 caractères")
    private String bankCode;

    @NotBlank(message = "Le numéro de compte est requis")
    @Size(max = 50, message = "Le numéro de compte ne doit pas dépasser 50 caractères")
    private String accountNumber;

    @NotBlank(message = "Le code IBAN est requis")
    @Size(max = 50, message = "Le code IBAN ne doit pas dépasser 50 caractères")
    private String iban;

    @NotBlank(message = "Le code SWIFT/BIC est requis")
    @Size(max = 50, message = "Le code SWIFT/BIC ne doit pas dépasser 50 caractères")
    private String swiftBic;

    @NotBlank(message = "Le nom du titulaire est requis")
    @Size(max = 100, message = "Le nom du titulaire ne doit pas dépasser 100 caractères")
    private String accountHolderName;

    @NotBlank(message = "Le type de compte est requis")
    private String accountType; // COURANT, ÉPARGNE, ENTREPRISE

    @NotNull(message = "Le statut principal est requis")
    private boolean isPrimary = false;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    @NotBlank(message = "Le pays est requis")
    @Size(max = 2, message = "Le code du pays doit contenir 2 caractères")
    private String countryCode;

    @NotBlank(message = "La devise est requise")
    @Size(max = 3, message = "Le code de la devise doit contenir 3 caractères")
    private String currency;
}