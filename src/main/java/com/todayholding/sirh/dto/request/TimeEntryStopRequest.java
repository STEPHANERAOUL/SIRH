package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour arrêter un pointage en cours.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeEntryStopRequest {
    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    @NotNull(message = "L'ID du pointage est requis")
    private Long timeEntryId;
}