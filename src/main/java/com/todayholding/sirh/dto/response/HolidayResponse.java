package com.todayholding.sirh.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Réponse détaillée pour un jour férié.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HolidayResponse {
    private Long id;
    private String name;
    private LocalDate date;
    private String description;
    private boolean isRecurring;
    private String recurringType; // ANNUEL, MENSUEL, HEBDOMADAIRE
    private Integer recurringDayOfMonth;
    private Integer recurringMonth;
    private String recurringDayOfWeek;
    private String countryCode;
    private String stateCode;
    private boolean isNational;
    private boolean isActive;
    private String type; // NATIONAL, REGIONAL, LOCAL
    private String createdBy;
    private LocalDate createdAt;
}
