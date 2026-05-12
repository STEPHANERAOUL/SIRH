package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour créer un pointage (début ou fin).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeEntryRequest {
    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    @Size(max = 100, message = "Le site ne doit pas dépasser 100 caractères")
    private String site;

    @Size(max = 255, message = "L'activité ne doit pas dépasser 255 caractères")
    private String activity;

    @Size(max = 20, message = "La latitude ne doit pas dépasser 20 caractères")
    @Pattern(regexp = "^[-+]?([1-8]?\\d(\\.\\d+)?|90(\\.0+)?)$", message = "La latitude doit être valide")
    private String latitude;

    @Size(max = 20, message = "La longitude ne doit pas dépasser 20 caractères")
    @Pattern(regexp = "^[-+]?(180(\\.0+)?|((1[0-7]\\d)|([1-9]?\\d))(\\.\\d+)?)$", message = "La longitude doit être valide")
    private String longitude;

    @Size(max = 50, message = "L'adresse IP ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$",
            message = "L'adresse IP doit être valide")
    private String ipAddress;

    @Size(max = 255, message = "Le user agent ne doit pas dépasser 255 caractères")
    private String userAgent;
}