package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Requête pour créer ou modifier un employé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {
    @NotBlank(message = "Le prénom est requis")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
    private String firstName;

    @NotBlank(message = "Le nom est requis")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String lastName;

    @NotNull(message = "La date de naissance est requise")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dob;

    @NotBlank(message = "Le contact est requis")
    @Size(max = 20, message = "Le contact ne doit pas dépasser 20 caractères")
    @Pattern(regexp = "^[+0-9\\s-]+$", message = "Le contact doit être un numéro de téléphone valide")
    private String contact;

    @NotBlank(message = "L'adresse est requise")
    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String address;

    @NotBlank(message = "Le service est requis")
    @Size(max = 100, message = "Le service ne doit pas dépasser 100 caractères")
    private String service;

    @NotBlank(message = "Le poste est requis")
    @Size(max = 100, message = "Le poste ne doit pas dépasser 100 caractères")
    private String position;

    @NotNull(message = "La date d'embauche est requise")
    @PastOrPresent(message = "La date d'embauche ne peut pas être dans le futur")
    private LocalDate hireDate;

    @NotBlank(message = "Le statut est requis")
    @Size(max = 50, message = "Le statut ne doit pas dépasser 50 caractères")
    private String status;

    @NotBlank(message = "La direction est requise")
    @Size(max = 100, message = "La direction ne doit pas dépasser 100 caractères")
    private String direction;

    @NotNull(message = "L'ID de l'utilisateur est requis")
    private Long userId;

    @Size(max = 1, message = "Le genre doit être un seul caractère (M/F)")
    @Pattern(regexp = "^[MF]$", message = "Le genre doit être M ou F")
    private String gender;

    @Size(max = 50, message = "Le statut marital ne doit pas dépasser 50 caractères")
    private String maritalStatus;

    @Size(max = 50, message = "La nationalité ne doit pas dépasser 50 caractères")
    private String nationality;

    @Size(max = 50, message = "Le numéro d'identité ne doit pas dépasser 50 caractères")
    private String identityNumber;

    private LocalDate identityExpiryDate;

    @Size(max = 100, message = "Le contact d'urgence ne doit pas dépasser 100 caractères")
    private String emergencyContactName;

    @Size(max = 20, message = "Le téléphone d'urgence ne doit pas dépasser 20 caractères")
    private String emergencyContactPhone;

    @Size(max = 10, message = "Le groupe sanguin ne doit pas dépasser 10 caractères")
    private String bloodGroup;

    private Long departmentId;
}