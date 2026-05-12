package com.todayholding.sirh.dto.response;

import com.todayholding.sirh.model.TimeEntryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Résumé d'un pointage pour les listes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeEntrySummaryResponse {
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationSeconds;
    private String site;
    private String activity;
    private TimeEntryStatus status;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
}
