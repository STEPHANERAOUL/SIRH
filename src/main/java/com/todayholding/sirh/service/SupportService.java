package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.SupportTicketRequest;
import com.todayholding.sirh.dto.response.SupportTicketResponse;
import com.todayholding.sirh.model.SupportTicket;
import com.todayholding.sirh.model.SupportTicketAttachment;
import com.todayholding.sirh.model.SupportTicketComment;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.*;
import com.todayholding.sirh.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des tickets de support.
 * Permet de créer, mettre à jour, supprimer et rechercher des tickets de support,
 * ainsi que de gérer les commentaires et les pièces jointes.
 */
@Service
public class SupportService {

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private SupportTicketCommentRepository supportTicketCommentRepository;

    @Autowired
    private SupportTicketAttachmentRepository supportTicketAttachmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private WebSocketService webSocketService;

    /**
     * Crée un nouveau ticket de support.
     * @param supportTicketRequest Requête contenant les détails du ticket.
     * @param attachments Pièces jointes (optionnelles).
     * @param createdBy Nom de l'utilisateur créant le ticket.
     * @return Réponse avec les détails du ticket créé.
     */
    @Transactional
    public SupportTicketResponse createSupportTicket(
            SupportTicketRequest supportTicketRequest,
            List<MultipartFile> attachments,
            String createdBy) {

        User requester = userRepository.findById(supportTicketRequest.getRequesterId())
                .orElseThrow(() -> new RuntimeException("Demandeur non trouvé"));

        // Créer le ticket
        SupportTicket ticket = SupportTicket.builder()
                .subject(supportTicketRequest.getSubject())
                .description(supportTicketRequest.getDescription())
                .priority(supportTicketRequest.getPriority())
                .category(supportTicketRequest.getCategory())
                .type(supportTicketRequest.getType())
                .status(supportTicketRequest.getStatus())
                .requesterId(requester.getId())
                .assignedToId(supportTicketRequest.getAssignedToId())
                .tags(supportTicketRequest.getTags())
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        SupportTicket savedTicket = supportTicketRepository.save(ticket);

        // Ajouter les pièces jointes
        if (attachments != null && !attachments.isEmpty()) {
            List<SupportTicketAttachment> attachmentEntities = new ArrayList<>();
            for (MultipartFile file : attachments) {
                try {
                    String filePath = documentService.uploadSupportAttachment(file, savedTicket.getId());
                    SupportTicketAttachment attachment = SupportTicketAttachment.builder()
                            .ticketId(savedTicket.getId())
                            .fileName(file.getOriginalFilename())
                            .filePath(filePath)
                            .fileSize(file.getSize())
                            .contentType(file.getContentType())
                            .createdAt(LocalDateTime.now())
                            .createdBy(createdBy)
                            .build();
                    attachmentEntities.add(attachment);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors de l'upload de la pièce jointe: " + e.getMessage());
                }
            }
            supportTicketAttachmentRepository.saveAll(attachmentEntities);
        }

        // Envoyer une notification au demandeur
        sendTicketNotification(savedTicket, requester, "Nouveau Ticket de Support Créé");

        // Envoyer une notification à l'assigné (si assigné)
        if (savedTicket.getAssignedToId() != null) {
            User assignedTo = userRepository.findById(savedTicket.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur assigné non trouvé"));
            sendTicketNotification(savedTicket, assignedTo, "Nouveau Ticket Assigné");
        }

        // Journaliser l'action
        auditLogService.logAction(
                createdBy,
                "CREATE_SUPPORT_TICKET",
                "SupportTicket",
                savedTicket.getId(),
                null,
                "Ticket de support créé: " + savedTicket.getSubject(),
                null
        );

        return mapToSupportTicketResponse(savedTicket);
    }

    /**
     * Récupère tous les tickets de support avec pagination.
     * @param status Filtre par statut (optionnel).
     * @param priority Filtre par priorité (optionnel).
     * @param assignedTo Filtre par ID de l'assigné (optionnel).
     * @param pageable Paramètres de pagination.
     * @return Page de tickets de support.
     */
    public Page<SupportTicketResponse> getAllSupportTickets(
            String status, String priority, Long assignedTo, Pageable pageable) {

        Page<SupportTicket> tickets;
        if (status != null && priority != null && assignedTo != null) {
            tickets = supportTicketRepository.findByStatusAndPriorityAndAssignedToId(
                    status, priority, assignedTo, pageable);
        } else if (status != null && priority != null) {
            tickets = supportTicketRepository.findByStatusAndPriority(status, priority, pageable);
        } else if (status != null && assignedTo != null) {
            tickets = supportTicketRepository.findByStatusAndAssignedToId(status, assignedTo, pageable);
        } else if (priority != null && assignedTo != null) {
            tickets = supportTicketRepository.findByPriorityAndAssignedToId(priority, assignedTo, pageable);
        } else if (status != null) {
            tickets = supportTicketRepository.findByStatus(status, pageable);
        } else if (priority != null) {
            tickets = supportTicketRepository.findByPriority(priority, pageable);
        } else if (assignedTo != null) {
            tickets = supportTicketRepository.findByAssignedToId(assignedTo, pageable);
        } else {
            tickets = supportTicketRepository.findAll(pageable);
        }

        return tickets.map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère un ticket de support par son ID.
     * @param id ID du ticket.
     * @return Réponse avec les détails du ticket.
     */
    public Optional<SupportTicketResponse> getSupportTicketById(Long id) {
        return supportTicketRepository.findById(id)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère les tickets de support d'un utilisateur.
     * @param username Nom d'utilisateur.
     * @param status Filtre par statut (optionnel).
     * @param pageable Paramètres de pagination.
     * @return Page de tickets de l'utilisateur.
     */
    public Page<SupportTicketResponse> getSupportTicketsByUser(String username, String status, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Page<SupportTicket> tickets;
        if (status != null) {
            tickets = supportTicketRepository.findByRequesterIdAndStatus(user.getId(), status, pageable);
        } else {
            tickets = supportTicketRepository.findByRequesterId(user.getId(), pageable);
        }

        return tickets.map(this::mapToSupportTicketResponse);
    }

    /**
     * Met à jour un ticket de support.
     * @param id ID du ticket à mettre à jour.
     * @param supportTicketRequest Requête contenant les nouveaux détails du ticket.
     * @return Réponse avec les détails du ticket mis à jour.
     */
    @Transactional
    public SupportTicketResponse updateSupportTicket(Long id, SupportTicketRequest supportTicketRequest) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

        ticket.setSubject(supportTicketRequest.getSubject());
        ticket.setDescription(supportTicketRequest.getDescription());
        ticket.setPriority(supportTicketRequest.getPriority());
        ticket.setCategory(supportTicketRequest.getCategory());
        ticket.setType(supportTicketRequest.getType());
        ticket.setAssignedToId(supportTicketRequest.getAssignedToId());
        ticket.setTags(supportTicketRequest.getTags());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_SUPPORT_TICKET",
                "SupportTicket",
                updatedTicket.getId(),
                null,
                "Ticket de support mis à jour: " + updatedTicket.getSubject(),
                null
        );

        return mapToSupportTicketResponse(updatedTicket);
    }

    /**
     * Assigne un ticket de support à un utilisateur.
     * @param id ID du ticket.
     * @param userId ID de l'utilisateur à qui assigner le ticket.
     * @return Réponse avec les détails du ticket assigné.
     */
    @Transactional
    public SupportTicketResponse assignSupportTicket(Long id, Long userId) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

        User assignedTo = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        ticket.setAssignedToId(userId);
        ticket.setStatus("IN_PROGRESS");
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        // Envoyer une notification à l'assigné
        sendTicketNotification(updatedTicket, assignedTo, "Ticket Assigné");

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "ASSIGN_SUPPORT_TICKET",
                "SupportTicket",
                updatedTicket.getId(),
                null,
                "Ticket de support assigné à l'utilisateur " + userId + ": " + updatedTicket.getSubject(),
                null
        );

        return mapToSupportTicketResponse(updatedTicket);
    }

    /**
     * Change le statut d'un ticket de support.
     * @param id ID du ticket.
     * @param status Nouveau statut.
     * @return Réponse avec les détails du ticket mis à jour.
     */
    @Transactional
    public SupportTicketResponse changeSupportTicketStatus(Long id, String status) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

        String oldStatus = ticket.getStatus();
        ticket.setStatus(status);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        // Mettre à jour les champs spécifiques selon le statut
        if (status.equals("RESOLVED")) {
            ticket.setResolvedAt(LocalDateTime.now());
            ticket.setResolvedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));
        } else if (status.equals("CLOSED")) {
            ticket.setClosedAt(LocalDateTime.now());
            ticket.setClosedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));
        }

        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        // Envoyer une notification au demandeur
        User requester = userRepository.findById(updatedTicket.getRequesterId())
                .orElseThrow(() -> new RuntimeException("Demandeur non trouvé"));
        sendTicketNotification(updatedTicket, requester, "Statut du Ticket Mis à Jour: " + status);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CHANGE_SUPPORT_TICKET_STATUS",
                "SupportTicket",
                updatedTicket.getId(),
                oldStatus,
                "Statut changé en: " + status,
                null
        );

        return mapToSupportTicketResponse(updatedTicket);
    }

    /**
     * Ajoute un commentaire à un ticket de support.
     * @param id ID du ticket.
     * @param comment Commentaire à ajouter.
     * @param attachments Pièces jointes (optionnelles).
     * @param createdBy Nom de l'utilisateur ajoutant le commentaire.
     * @return Réponse avec les détails du ticket mis à jour.
     */
    @Transactional
    public SupportTicketResponse addCommentToSupportTicket(
            Long id, String comment, List<MultipartFile> attachments, String createdBy) {

        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

        // Créer le commentaire
        SupportTicketComment commentEntity = SupportTicketComment.builder()
                .ticketId(id)
                .comment(comment)
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        SupportTicketComment savedComment = supportTicketCommentRepository.save(commentEntity);

        // Ajouter les pièces jointes
        if (attachments != null && !attachments.isEmpty()) {
            List<SupportTicketAttachment> attachmentEntities = new ArrayList<>();
            for (MultipartFile file : attachments) {
                String filePath = documentService.uploadSupportAttachment(file, id);
                SupportTicketAttachment attachment = SupportTicketAttachment.builder()
                        .ticketId(id)
                        .commentId(savedComment.getId())
                        .fileName(file.getOriginalFilename())
                        .filePath(filePath)
                        .fileSize(file.getSize())
                        .contentType(file.getContentType())
                        .createdAt(LocalDateTime.now())
                        .createdBy(createdBy)
                        .build();
                attachmentEntities.add(attachment);
            }
            supportTicketAttachmentRepository.saveAll(attachmentEntities);
        }

        // Mettre à jour le ticket (dernière activité)
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setUpdatedBy(createdBy);
        supportTicketRepository.save(ticket);

        // Envoyer des notifications
        User requester = userRepository.findById(ticket.getRequesterId())
                .orElseThrow(() -> new RuntimeException("Demandeur non trouvé"));
        sendTicketNotification(ticket, requester, "Nouveau Commentaire sur le Ticket");

        if (ticket.getAssignedToId() != null && !ticket.getAssignedToId().equals(requester.getId())) {
            User assignedTo = userRepository.findById(ticket.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur assigné non trouvé"));
            sendTicketNotification(ticket, assignedTo, "Nouveau Commentaire sur le Ticket Assigné");
        }

        // Journaliser l'action
        auditLogService.logAction(
                createdBy,
                "ADD_SUPPORT_TICKET_COMMENT",
                "SupportTicket",
                ticket.getId(),
                null,
                "Commentaire ajouté au ticket: " + ticket.getSubject(),
                null
        );

        return mapToSupportTicketResponse(ticket);
    }

    /**
     * Supprime un ticket de support.
     * @param id ID du ticket à supprimer.
     */
    @Transactional
    public void deleteSupportTicket(Long id) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

        // Supprimer les commentaires et pièces jointes
        supportTicketCommentRepository.deleteByTicketId(id);
        List<SupportTicketAttachment> attachments = supportTicketAttachmentRepository.findByTicketId(id);
        for (SupportTicketAttachment attachment : attachments) {
            documentService.deleteSupportAttachment(attachment.getFilePath());
        }
        supportTicketAttachmentRepository.deleteByTicketId(id);

        supportTicketRepository.delete(ticket);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_SUPPORT_TICKET",
                "SupportTicket",
                id,
                null,
                "Ticket de support supprimé: " + ticket.getSubject(),
                null
        );
    }

    /**
     * Récupère les tickets de support par statut.
     * @param status Statut des tickets.
     * @param pageable Paramètres de pagination.
     * @return Page de tickets avec le statut spécifié.
     */
    public Page<SupportTicketResponse> getSupportTicketsByStatus(String status, Pageable pageable) {
        return supportTicketRepository.findByStatus(status, pageable)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère les tickets de support par priorité.
     * @param priority Priorité des tickets.
     * @param pageable Paramètres de pagination.
     * @return Page de tickets avec la priorité spécifiée.
     */
    public Page<SupportTicketResponse> getSupportTicketsByPriority(String priority, Pageable pageable) {
        return supportTicketRepository.findByPriority(priority, pageable)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère les tickets de support par catégorie.
     * @param category Catégorie des tickets.
     * @param pageable Paramètres de pagination.
     * @return Page de tickets avec la catégorie spécifiée.
     */
    public Page<SupportTicketResponse> getSupportTicketsByCategory(String category, Pageable pageable) {
        return supportTicketRepository.findByCategory(category, pageable)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère les tickets de support par type.
     * @param type Type des tickets.
     * @param pageable Paramètres de pagination.
     * @return Page de tickets avec le type spécifié.
     */
    public Page<SupportTicketResponse> getSupportTicketsByType(String type, Pageable pageable) {
        return supportTicketRepository.findByType(type, pageable)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Recherche des tickets de support par sujet ou description.
     * @param query Requête de recherche.
     * @param pageable Paramètres de pagination.
     * @return Page de tickets correspondant à la recherche.
     */
    public Page<SupportTicketResponse> searchSupportTickets(String query, Pageable pageable) {
        return supportTicketRepository.searchBySubjectOrDescription(query, pageable)
                .map(this::mapToSupportTicketResponse);
    }

    /**
     * Récupère les statistiques des tickets de support.
     * @param period Période (optionnelle, ex: "2024-01").
     * @return Map avec les statistiques.
     */
    public Map<String, Object> getSupportTicketStats(String period) {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques globales
        long totalTickets = supportTicketRepository.count();
        long openTickets = supportTicketRepository.countByStatus("OPEN");
        long inProgressTickets = supportTicketRepository.countByStatus("IN_PROGRESS");
        long resolvedTickets = supportTicketRepository.countByStatus("RESOLVED");
        long closedTickets = supportTicketRepository.countByStatus("CLOSED");

        stats.put("totalTickets", totalTickets);
        stats.put("openTickets", openTickets);
        stats.put("inProgressTickets", inProgressTickets);
        stats.put("resolvedTickets", resolvedTickets);
        stats.put("closedTickets", closedTickets);

        // Statistiques par priorité
        Map<String, Long> ticketsByPriority = new HashMap<>();
        Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach(priority -> {
            ticketsByPriority.put(priority, supportTicketRepository.countByPriority(priority));
        });
        stats.put("ticketsByPriority", ticketsByPriority);

        // Statistiques par catégorie
        Map<String, Long> ticketsByCategory = (Map<String, Long>) supportTicketRepository.countByCategory();
        stats.put("ticketsByCategory", ticketsByCategory);

        // Statistiques par type
        Map<String, Long> ticketsByType = (Map<String, Long>) supportTicketRepository.countByType();
        stats.put("ticketsByType", ticketsByType);

        // Statistiques par statut
        Map<String, Long> ticketsByStatus = (Map<String, Long>) supportTicketRepository.countByStatus();
        stats.put("ticketsByStatus", ticketsByStatus);

        // Statistiques par demandeur
        Map<String, Long> ticketsByRequester = (Map<String, Long>) supportTicketRepository.countByRequesterId();
        stats.put("ticketsByRequester", ticketsByRequester);

        // Statistiques par assigné
        Map<String, Long> ticketsByAssigned = (Map<String, Long>) supportTicketRepository.countByAssignedToId();
        stats.put("ticketsByAssigned", ticketsByAssigned);

        // Temps moyen de résolution
        List<SupportTicket> resolvedTicketsList = supportTicketRepository.findByStatus("RESOLVED");
        long totalResolutionTime = resolvedTicketsList.stream()
                .mapToLong(ticket -> java.time.Duration.between(
                        ticket.getCreatedAt(),
                        ticket.getResolvedAt() != null ? ticket.getResolvedAt() : LocalDateTime.now()
                ).toHours())
                .sum();
        double avgResolutionTime = resolvedTicketsList.isEmpty() ? 0 :
                (double) totalResolutionTime / resolvedTicketsList.size();
        stats.put("avgResolutionTimeHours", avgResolutionTime);

        // Taux de résolution
        double resolutionRate = totalTickets > 0 ?
                (double) (resolvedTickets + closedTickets) / totalTickets * 100 : 0;
        stats.put("resolutionRate", resolutionRate);

        return stats;
    }

    /**
     * Vérifie si un ticket est assigné à un utilisateur.
     * @param ticketId ID du ticket.
     * @param username Nom d'utilisateur.
     * @return true si le ticket est assigné à l'utilisateur, false sinon.
     */
    public boolean isAssignedToUser(Long ticketId, String username) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket non trouvé"));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return ticket.getAssignedToId() != null && ticket.getAssignedToId().equals(user.getId());
    }

    /**
     * Envoie une notification liée à un ticket.
     */
    private void sendTicketNotification(SupportTicket ticket, User recipient, String message) {
        // Créer une notification in-app
        com.todayholding.sirh.model.Notification notification = com.todayholding.sirh.model.Notification.builder()
                .title("Ticket de Support: " + ticket.getSubject())
                .message(message)
                .type("SUPPORT_TICKET")
                .entityType("SUPPORT_TICKET")
                .entityId(ticket.getId())
                .recipientId(recipient.getId())
                .priority("MEDIUM")
                .actionUrl("/support/tickets/" + ticket.getId())
                .createdAt(LocalDateTime.now())
                .createdBy("SYSTEM")
                .build();

        notificationService.createNotification(
                mapToNotificationRequest(notification),
                "SYSTEM"
        );

        // Envoyer une notification via WebSocket
        webSocketService.sendNotificationToUser(
                recipient.getId(),
                notificationService.mapToNotificationResponse(notification)
        );
    }

    /**
     * Convertit une entité SupportTicket en SupportTicketResponse.
     */
    private SupportTicketResponse mapToSupportTicketResponse(SupportTicket ticket) {
        User requester = userRepository.findById(ticket.getRequesterId())
                .orElseThrow(() -> new RuntimeException("Demandeur non trouvé"));

        User assignedTo = ticket.getAssignedToId() != null ?
                userRepository.findById(ticket.getAssignedToId())
                        .orElseThrow(() -> new RuntimeException("Utilisateur assigné non trouvé")) :
                null;

        // Récupérer les commentaires
        List<SupportTicketComment> comments = supportTicketCommentRepository.findByTicketId(ticket.getId());
        List<Map<String, Object>> commentResponses = comments.stream()
                .map(comment -> {
                    User commentUser = userRepository.findById(comment.getCreatedBy())
                            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                    Map<String, Object> commentMap = new HashMap<>();
                    commentMap.put("id", comment.getId());
                    commentMap.put("comment", comment.getComment());
                    commentMap.put("createdAt", comment.getCreatedAt());
                    commentMap.put("createdBy", comment.getCreatedBy());
                    commentMap.put("createdByName", commentUser.getFirstName() + " " + commentUser.getLastName());
                    return commentMap;
                })
                .collect(Collectors.toList());

        // Récupérer les pièces jointes
        List<SupportTicketAttachment> attachments = supportTicketAttachmentRepository.findByTicketId(ticket.getId());
        List<Map<String, Object>> attachmentResponses = attachments.stream()
                .map(attachment -> {
                    Map<String, Object> attachmentMap = new HashMap<>();
                    attachmentMap.put("id", attachment.getId());
                    attachmentMap.put("fileName", attachment.getFileName());
                    attachmentMap.put("fileSize", attachment.getFileSize());
                    attachmentMap.put("contentType", attachment.getContentType());
                    attachmentMap.put("fileUrl", documentService.getFileUrl(attachment.getFilePath()));
                    return attachmentMap;
                })
                .collect(Collectors.toList());

        return SupportTicketResponse.builder()
                .id(ticket.getId())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .priority(ticket.getPriority())
                .category(ticket.getCategory())
                .type(ticket.getType())
                .status(ticket.getStatus())
                .requesterId(ticket.getRequesterId())
                .requesterUsername(requester.getUsername())
                .requesterName(requester.getFirstName() + " " + requester.getLastName())
                .assignedToId(ticket.getAssignedToId())
                .assignedToUsername(assignedTo != null ? assignedTo.getUsername() : null)
                .assignedToName(assignedTo != null ? assignedTo.getFirstName() + " " + assignedTo.getLastName() : null)
                .createdAt(ticket.getCreatedAt())
                .createdBy(ticket.getCreatedBy())
                .updatedAt(ticket.getUpdatedAt())
                .updatedBy(ticket.getUpdatedBy())
                .resolvedAt(ticket.getResolvedAt())
                .resolvedBy(ticket.getResolvedBy())
                .closedAt(ticket.getClosedAt())
                .closedBy(ticket.getClosedBy())
                .comments(commentResponses)
                .attachments(attachmentResponses)
                .tags(ticket.getTags())
                .build();
    }

    /**
     * Convertit une entité Notification en NotificationRequest.
     */
    private com.todayholding.sirh.dto.request.NotificationRequest mapToNotificationRequest(
            com.todayholding.sirh.model.Notification notification) {
        return com.todayholding.sirh.dto.request.NotificationRequest.builder()
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .entityType(notification.getEntityType())
                .entityId(notification.getEntityId())
                .recipientId(notification.getRecipientId())
                .priority(notification.getPriority())
                .actionUrl(notification.getActionUrl())
                .metadata(notification.getMetadata())
                .build();
    }
}