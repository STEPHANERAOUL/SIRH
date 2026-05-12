package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Requête pour l'import massif d'employés depuis un fichier Excel.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkEmployeeRequest {
    @NotNull(message = "Le fichier est requis")
    private MultipartFile file;

    @NotEmpty(message = "Au moins un rôle doit être spécifié")
    private List<String> defaultRoles;

    @Size(max = 100, message = "La direction par défaut ne doit pas dépasser 100 caractères")
    private String defaultDirection;

    @Size(max = 100, message = "Le service par défaut ne doit pas dépasser 100 caractères")
    private String defaultService;

    @Size(max = 100, message = "Le poste par défaut ne doit pas dépasser 100 caractères")
    private String defaultPosition;

    private Long defaultDepartmentId;
}