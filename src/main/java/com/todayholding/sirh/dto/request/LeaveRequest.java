package com.todayholding.sirh.dto.request;

import com.todayholding.sirh.model.LeaveType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * Requête pour créer une demande de congé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest {
    @NotNull(message = "Le type de congé est requis")
    private LeaveType type;

    @NotNull(message = "La date de début est requise")
    @FutureOrPresent(message = "La date de début ne peut pas être dans le passé")
    private LocalDate startDate;

    @NotNull(message = "La date de fin est requise")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate endDate;

    @Size(max = 500, message = "La raison ne doit pas dépasser 500 caractères")
    private String reason;

    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    private List<MultipartFile> attachments;

    @Size(max = 255, message = "Le commentaire ne doit pas dépasser 255 caractères")
    private String comments;
}