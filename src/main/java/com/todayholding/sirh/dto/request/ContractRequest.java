package com.todayholding.sirh.dto.request;

import com.todayholding.sirh.model.ContractStatus;
import com.todayholding.sirh.model.ContractType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

/**
 * Requête pour créer ou modifier un contrat.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractRequest {
    @NotBlank(message = "Le numéro de contrat est requis")
    @Size(max = 50, message = "Le numéro de contrat ne doit pas dépasser 50 caractères")
    private String contractNumber;

    @NotNull(message = "Le type de contrat est requis")
    private ContractType type;

    @NotNull(message = "La date de début est requise")
    @PastOrPresent(message = "La date de début ne peut pas être dans le futur")
    private LocalDate startDate;

    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate endDate;

    @NotNull(message = "Le salaire est requis")
    @Positive(message = "Le salaire doit être positif")
    private double salary;

    private boolean isActive = true;

    @NotNull(message = "Le statut est requis")
    private ContractStatus status;

    @Size(max = 1000, message = "Les clauses ne doivent pas dépasser 1000 caractères")
    private String clauses;

    @NotNull(message = "L'ID de l'employé est requis")
    private Long employeeId;

    private MultipartFile signatureFile;

    @Size(max = 255, message = "La raison ne doit pas dépasser 255 caractères")
    private String reason;
}