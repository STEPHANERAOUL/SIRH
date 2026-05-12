package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HolidayRequest {

    @NotBlank(message = "Le nom du jour férié est requis")
    @Size(max = 100, message = "Le nom du jour férié ne doit pas dépasser 100 caractères")
    private String name;

    @NotNull(message = "La date est requise")
    private LocalDate date;

    @NotBlank(message = "Le code du pays est requis")
    @Size(max = 2, message = "Le code du pays doit contenir 2 caractères")
    private String countryCode;

    @Size(max = 2, message = "Le code de l'état/region ne doit pas dépasser 2 caractères")
    private String stateCode;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "Le statut est requis")
    private boolean isActive = true;

    @NotNull(message = "Le type est requis")
    private String type = "NATIONAL"; // NATIONAL, REGIONAL, LOCAL

    @NotNull(message = "Le statut de répétition est requis")
    private boolean isRecurring = false; // Si le jour férié est répétitif (ex: tous les ans)
}