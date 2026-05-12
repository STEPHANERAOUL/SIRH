package com.todayholding.sirh.dto.response;


import com.todayholding.sirh.model.TimeEntryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse détaillée pour un pointage.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeEntryResponse {
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationSeconds;
    private String durationFormatted; // Format "HH:MM:SS"
    private String site;
    private String activity;
    private TimeEntryStatus status;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private String employeePosition;
    private String latitude;
    private String longitude;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}