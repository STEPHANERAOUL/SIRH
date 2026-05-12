package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    @NotBlank(message = "Le nom d'utilisateur est requis")
    @Size(min = 4, max = 50, message = "Le nom d'utilisateur doit contenir entre 4 et 50 caractères")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres et underscores")
    private String username;

    @NotBlank(message = "Le prénom est requis")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
    private String firstName;

    @NotBlank(message = "Le nom de famille est requis")
    @Size(max = 100, message = "Le nom de famille ne doit pas dépasser 100 caractères")
    private String lastName;

    @Email(message = "L'email doit être valide")
    @NotBlank(message = "L'email est requis")
    @Size(max = 255, message = "L'email ne doit pas dépasser 255 caractères")
    private String email;

    @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,100}$",
            message = "Le mot de passe doit contenir au moins une majuscule, une minuscule, un chiffre et un caractère spécial"
    )
    private String password;

    @Size(max = 20, message = "Le numéro de téléphone ne doit pas dépasser 20 caractères")
    private String contact;

    @NotNull(message = "La liste des rôles est requise")
    private List<Long> roleIds;

    private Long employeeId; // ID de l'employé associé (optionnel)

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String address;

    private Boolean isActive = true; // Statut de l'utilisateur

    private Boolean isAccountLocked = false; // Compte verrouillé

    private Boolean is2faEnabled = false; // 2FA activé

    private String twoFactorMethod; // Méthode 2FA (TOTP, SMS, EMAIL)

    private String secret2fa; // Secret pour TOTP
}
