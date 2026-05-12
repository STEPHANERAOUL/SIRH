package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer ou modifier un département.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRequest {
    @NotBlank(message = "Le nom du département est requis")
    @Size(max = 100, message = "Le nom du département ne doit pas dépasser 100 caractères")
    private String name;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @Size(max = 50, message = "Le centre de coût ne doit pas dépasser 50 caractères")
    private String costCenter;

    @Size(max = 50, message = "Le code budgétaire ne doit pas dépasser 50 caractères")
    private String budgetCode;

    @Size(max = 100, message = "La localisation ne doit pas dépasser 100 caractères")
    private String location;

    @Size(max = 2, min = 2, message = "Le code pays doit contenir exactement 2 caractères")
    private String countryCode = "CM";

    @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères")
    private String city;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String address;

    @Size(max = 10, message = "L'indicatif téléphonique ne doit pas dépasser 10 caractères")
    private String phoneCode;

    @Size(max = 20, message = "Le numéro de téléphone ne doit pas dépasser 20 caractères")
    @Pattern(regexp = "^[+0-9\\s-]*$", message = "Le numéro de téléphone doit être valide")
    private String phone;

    @Size(max = 100, message = "L'email ne doit pas dépasser 100 caractères")
    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le statut est requis")
    @Size(max = 20, message = "Le statut ne doit pas dépasser 20 caractères")
    private String status = "ACTIF";

    private boolean isActive = true;

    private Long parentId;

    private Long headOfDepartmentId;
}
