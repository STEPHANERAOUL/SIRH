package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Réponse détaillée pour un document.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentResponse {
    private Long id;
    private String name;
    private String originalFileName;
    private String type;
    private String category; // CONTRAT, CV, IDENTITY, LEAVE_ATTACHMENT, OTHER
    private long fileSize;
    private String fileSizeFormatted; // Format "1.2 MB"
    private String fileUrl;
    private String storageType; // LOCAL, S3, DATABASE
    private LocalDateTime uploadedAt;
    private String uploadedBy;
    private String description;
    private boolean isPublic;
    private LocalDateTime expiryDate;
    private Long employeeId;
    private String employeeMatricule;
    private String employeeName;
    private Long userId;
    private String username;
    private String downloadUrl;
    private String previewUrl; // Pour les images/PDFs
}
