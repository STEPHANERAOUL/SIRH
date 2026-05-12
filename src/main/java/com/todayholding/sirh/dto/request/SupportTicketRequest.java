package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketRequest {
    @NotBlank(message = "Le sujet est requis")
    @Size(max = 100)
    private String subject;

    @NotBlank(message = "La description est requise")
    @Size(max = 2000)
    private String description;

    @NotBlank(message = "La priorité est requise")
    private String priority = "MEDIUM"; // LOW, MEDIUM, HIGH, CRITICAL

    @NotNull(message = "La catégorie est requise")
    private String category;

    @Size(max = 50)
    private String type;

    @NotNull(message = "L'ID du demandeur est requis")
    private Long requesterId;

    private Long assignedToId;
    private String status = "OPEN";
    private List<String> tags;
    private List<Long> attachmentIds;
}
