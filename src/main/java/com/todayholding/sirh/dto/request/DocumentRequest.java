package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * Requête pour télécharger un document.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentRequest {
    @NotBlank(message = "La catégorie est requise")
    @Pattern(regexp = "^(CONTRAT|CV|IDENTITY|LEAVE_ATTACHMENT|PAYROLL|OTHER)$",
            message = "La catégorie doit être CONTRAT, CV, IDENTITY, LEAVE_ATTACHMENT, PAYROLL ou OTHER")
    private String category;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    private boolean isPublic = false;

    private LocalDateTime expiryDate;

    private Long employeeId;

    private Long userId;

    @NotNull(message = "Le fichier est requis")
    private MultipartFile file;
}