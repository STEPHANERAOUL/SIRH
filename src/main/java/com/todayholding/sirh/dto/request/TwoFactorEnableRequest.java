package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TwoFactorEnableRequest {
    @NotBlank(message = "Le code de vérification est requis")
    @Size(min = 6, max = 6, message = "Le code doit contenir exactement 6 chiffres")
    private String code;

    @NotBlank(message = "La méthode est requise")
    private String method; // TOTP, SMS, EMAIL

    @NotBlank(message = "Le secret est requis pour TOTP")
    private String secret; // Requise uniquement pour TOTP
}
