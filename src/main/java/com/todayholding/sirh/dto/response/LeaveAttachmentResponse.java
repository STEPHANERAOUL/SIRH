package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse pour une pièce jointe à une demande de congé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveAttachmentResponse {
    private Long id;
    private String name;
    private String originalFileName;
    private String type;
    private long fileSize;
    private String fileUrl;
    private String storageType;
    private LocalDateTime uploadedAt;
    private String uploadedBy;
    private String description;
    private boolean isRequired;
    private Long leaveId;
}
