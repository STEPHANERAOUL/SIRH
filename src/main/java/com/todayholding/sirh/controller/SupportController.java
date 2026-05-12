package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.SupportTicketRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.SupportTicketResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.SupportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/support")
@Tag(name = "Support", description = "Endpoints pour la gestion des tickets de support")
public class SupportController {

    @Autowired
    private SupportService supportService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un ticket de support", description = "Crée un nouveau ticket de support")
    @PostMapping("/tickets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> createSupportTicket(
            @Valid @RequestBody SupportTicketRequest ticketRequest,
            @RequestParam(required = false) List<MultipartFile> attachments,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            SupportTicketResponse response = supportService.createSupportTicket(ticketRequest, attachments, username);

            auditLogService.logAction(
                    username,
                    "CREATE_SUPPORT_TICKET",
                    "SupportTicket",
                    response.getId(),
                    null,
                    "Ticket de support créé: " + response.getSubject(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Ticket de support créé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les tickets de support", description = "Récupère la liste de tous les tickets de support avec pagination")
    @GetMapping("/tickets")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<SupportTicketResponse>>> getAllSupportTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SupportTicketResponse> tickets = supportService.getAllSupportTickets(
                    status, priority, assignedTo, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_SUPPORT_TICKETS",
                    "SupportTicket",
                    null,
                    null,
                    "Liste des tickets de support récupérée (statut: " + status +
                            ", priorité: " + priority +
                            ", assigné à: " + assignedTo + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des tickets de support récupérée avec succès", tickets));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des tickets de support: " + e.getMessage(), "SUPPORT_TICKETS_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un ticket de support par ID", description = "Récupère les détails d'un ticket de support spécifique")
    @GetMapping("/tickets/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> getSupportTicketById(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            return supportService.getSupportTicketById(id)
                    .map(ticket -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_SUPPORT_TICKET",
                                "SupportTicket",
                                ticket.getId(),
                                null,
                                "Ticket de support consulté: " + ticket.getSubject(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Ticket de support trouvé", ticket));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les tickets de support de l'utilisateur connecté", description = "Récupère les tickets de support créés par l'utilisateur actuellement connecté")
    @GetMapping("/tickets/me")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<SupportTicketResponse>>> getMySupportTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SupportTicketResponse> tickets = supportService.getSupportTicketsByUser(username, status, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_SUPPORT_TICKETS",
                    "SupportTicket",
                    null,
                    null,
                    "Liste des tickets de support de l'utilisateur connecté récupérée (statut: " + status + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos tickets de support récupérés avec succès", tickets));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos tickets de support: " + e.getMessage(), "MY_SUPPORT_TICKETS_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un ticket de support", description = "Met à jour un ticket de support existant")
    @PutMapping("/tickets/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or (hasRole('PERSONNEL_MANAGER') and @supportService.isAssignedToUser(#id, authentication.name))")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> updateSupportTicket(
            @PathVariable Long id,
            @Valid @RequestBody SupportTicketRequest ticketRequest,
            HttpServletRequest request) {
        try {
            SupportTicketResponse response = supportService.updateSupportTicket(id, ticketRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_SUPPORT_TICKET",
                    "SupportTicket",
                    response.getId(),
                    null,
                    "Ticket de support mis à jour: " + response.getSubject(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Ticket de support mis à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Assigner un ticket de support", description = "Assigne un ticket de support à un utilisateur")
    @PostMapping("/tickets/{id}/assign")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> assignSupportTicket(
            @PathVariable Long id,
            @RequestParam Long userId,
            HttpServletRequest request) {
        try {
            SupportTicketResponse response = supportService.assignSupportTicket(id, userId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ASSIGN_SUPPORT_TICKET",
                    "SupportTicket",
                    response.getId(),
                    null,
                    "Ticket de support assigné à l'utilisateur " + userId + ": " + response.getSubject(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Ticket de support assigné avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'assignation du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_ASSIGN_FAILED")
            );
        }
    }

    @Operation(summary = "Changer le statut d'un ticket de support", description = "Change le statut d'un ticket de support (OUVERT, EN_COURS, RESOLU, FERME)")
    @PostMapping("/tickets/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or (hasRole('PERSONNEL_MANAGER') and @supportService.isAssignedToUser(#id, authentication.name))")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> changeSupportTicketStatus(
            @PathVariable Long id,
            @RequestParam String status,
            HttpServletRequest request) {
        try {
            SupportTicketResponse response = supportService.changeSupportTicketStatus(id, status);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHANGE_SUPPORT_TICKET_STATUS",
                    "SupportTicket",
                    response.getId(),
                    null,
                    "Statut du ticket de support changé en " + status + ": " + response.getSubject(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statut du ticket de support changé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du changement de statut du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_STATUS_CHANGE_FAILED")
            );
        }
    }

    @Operation(summary = "Ajouter un commentaire à un ticket de support", description = "Ajoute un commentaire à un ticket de support existant")
    @PostMapping("/tickets/{id}/comments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> addCommentToSupportTicket(
            @PathVariable Long id,
            @RequestParam String comment,
            @RequestParam(required = false) List<MultipartFile> attachments,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            SupportTicketResponse response = supportService.addCommentToSupportTicket(id, comment, attachments, username);

            auditLogService.logAction(
                    username,
                    "ADD_SUPPORT_TICKET_COMMENT",
                    "SupportTicket",
                    response.getId(),
                    null,
                    "Commentaire ajouté au ticket de support " + id + ": " + comment.substring(0, Math.min(comment.length(), 50)) + "...",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Commentaire ajouté avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'ajout du commentaire: " + e.getMessage(), "SUPPORT_TICKET_COMMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un ticket de support", description = "Supprime un ticket de support")
    @DeleteMapping("/tickets/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteSupportTicket(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            SupportTicketResponse ticket = supportService.getSupportTicketById(id)
                    .orElseThrow(() -> new RuntimeException("Ticket de support non trouvé"));

            supportService.deleteSupportTicket(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_SUPPORT_TICKET",
                    "SupportTicket",
                    id,
                    null,
                    "Ticket de support supprimé: " + ticket.getSubject(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Ticket de support supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du ticket de support: " + e.getMessage(), "SUPPORT_TICKET_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les tickets de support par statut", description = "Récupère les tickets de support ayant un statut spécifique")
    @GetMapping("/tickets/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<SupportTicketResponse>>> getSupportTicketsByStatus(
            @PathVariable String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SupportTicketResponse> tickets = supportService.getSupportTicketsByStatus(status, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SUPPORT_TICKETS_BY_STATUS",
                    "SupportTicket",
                    null,
                    null,
                    "Liste des tickets de support avec le statut " + status + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tickets de support par statut récupérés avec succès", tickets));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des tickets de support par statut: " + e.getMessage(), "SUPPORT_TICKETS_BY_STATUS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les tickets de support par priorité", description = "Récupère les tickets de support ayant une priorité spécifique")
    @GetMapping("/tickets/priority/{priority}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<SupportTicketResponse>>> getSupportTicketsByPriority(
            @PathVariable String priority,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SupportTicketResponse> tickets = supportService.getSupportTicketsByPriority(priority, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SUPPORT_TICKETS_BY_PRIORITY",
                    "SupportTicket",
                    null,
                    null,
                    "Liste des tickets de support avec la priorité " + priority + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tickets de support par priorité récupérés avec succès", tickets));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des tickets de support par priorité: " + e.getMessage(), "SUPPORT_TICKETS_BY_PRIORITY_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des tickets de support", description = "Recherche des tickets de support par sujet, description, etc.")
    @GetMapping("/tickets/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Page<SupportTicketResponse>>> searchSupportTickets(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SupportTicketResponse> tickets = supportService.searchSupportTickets(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_SUPPORT_TICKETS",
                    "SupportTicket",
                    null,
                    null,
                    "Recherche de tickets de support avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", tickets));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de tickets de support: " + e.getMessage(), "SUPPORT_TICKET_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des tickets de support", description = "Récupère les statistiques sur les tickets de support (par statut, priorité, utilisateur)")
    @GetMapping("/tickets/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSupportTicketStats(
            @RequestParam(required = false) String period,
            HttpServletRequest request) {
        try {
            Map<String, Object> stats = supportService.getSupportTicketStats(period);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SUPPORT_TICKET_STATS",
                    "SupportTicket",
                    null,
                    null,
                    "Statistiques des tickets de support récupérées pour la période: " + period,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des tickets de support récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des tickets de support: " + e.getMessage(), "SUPPORT_TICKET_STATS_FAILED")
            );
        }
    }
}
