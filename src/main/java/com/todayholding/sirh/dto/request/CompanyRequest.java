package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {

    @NotBlank(message = "Le nom de l'entreprise est requis")
    @Size(max = 100, message = "Le nom de l'entreprise ne doit pas dépasser 100 caractères")
    private String name;

    @NotBlank(message = "Le code de l'entreprise est requis")
    @Size(max = 20, message = "Le code de l'entreprise ne doit pas dépasser 20 caractères")
    private String code;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    @NotBlank(message = "L'adresse est requise")
    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String address;

    @NotBlank(message = "Le pays est requis")
    @Size(max = 2, message = "Le code du pays doit contenir 2 caractères")
    private String countryCode;

    @NotBlank(message = "La ville est requise")
    @Size(max = 50, message = "La ville ne doit pas dépasser 50 caractères")
    private String city;

    @NotBlank(message = "Le code postal est requis")
    @Size(max = 20, message = "Le code postal ne doit pas dépasser 20 caractères")
    private String postalCode;

    @NotBlank(message = "Le numéro de téléphone est requis")
    @Size(max = 20, message = "Le numéro de téléphone ne doit pas dépasser 20 caractères")
    private String phone;

    @Email(message = "L'email doit être valide")
    @NotBlank(message = "L'email est requis")
    @Size(max = 255, message = "L'email ne doit pas dépasser 255 caractères")
    private String email;

    @NotBlank(message = "Le site web est requis")
    @Size(max = 255, message = "Le site web ne doit pas dépasser 255 caractères")
    private String website;

    @NotBlank(message = "Le secteur d'activité est requis")
    @Size(max = 100, message = "Le secteur d'activité ne doit pas dépasser 100 caractères")
    private String industry;

    @NotBlank(message = "La devise est requise")
    @Size(max = 3, message = "Le code de la devise doit contenir 3 caractères")
    private String currency;

    @NotNull(message = "Le nombre d'employés est requis")
    @Min(value = 1, message = "Le nombre d'employés doit être supérieur à 0")
    private Integer employeeCount;

    @NotBlank(message = "Le numéro d'immatriculation est requis")
    @Size(max = 50, message = "Le numéro d'immatriculation ne doit pas dépasser 50 caractères")
    private String registrationNumber;

    @NotBlank(message = "Le numéro de TVA est requis")
    @Size(max = 50, message = "Le numéro de TVA ne doit pas dépasser 50 caractères")
    private String vatNumber;

    @NotNull(message = "Le statut est requis")
    private boolean isActive = true;

    @Size(max = 500, message = "Le logo ne doit pas dépasser 500 caractères")
    private String logoUrl;

    @Size(max = 255, message = "Le slogan ne doit pas dépasser 255 caractères")
    private String slogan;
}