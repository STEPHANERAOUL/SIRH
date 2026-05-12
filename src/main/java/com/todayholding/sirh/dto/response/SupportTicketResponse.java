package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportTicketResponse {
    private Long id;
    private String subject;
    private String description;
    private String priority;
    private String category;
    private String type;
    private String status;
    private Long requesterId;
    private String requesterUsername;
    private String requesterName;
    private Long assignedToId;
    private String assignedToUsername;
    private String assignedToName;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    private LocalDateTime closedAt;
    private String closedBy;
    private List<Map<String, Object>> comments;
    private List<Map<String, Object>> attachments;
    private List<String> tags;
    private Map<String, Object> metadata;
}