package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignatureResponse {
    private Long id;
    private String documentType;
    private Long documentId;
    private String reason;
    private String description;
    private String signatureType;
    private String certificateId;
    private Long userId;
    private String username;
    private String userFullName;
    private LocalDateTime signedAt;
    private String ipAddress;
    private String userAgent;
    private String signatureData; // Données de la signature (base64 pour les images)
    private boolean isValid;
    private LocalDateTime verifiedAt;
}
