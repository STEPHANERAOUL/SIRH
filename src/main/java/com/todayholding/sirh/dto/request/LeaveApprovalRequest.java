package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Requête pour approuver ou rejeter une demande de congé.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveApprovalRequest {
    @NotNull(message = "L'ID du congé est requis")
    private Long leaveId;

    @NotBlank(message = "L'action est requise (APPROVE ou REJECT)")
    @Pattern(regexp = "^(APPROVE|REJECT)$", message = "L'action doit être APPROVE ou REJECT")
    private String action;

    @Size(max = 500, message = "Les commentaires ne doivent pas dépasser 500 caractères")
    private String comments;
}
