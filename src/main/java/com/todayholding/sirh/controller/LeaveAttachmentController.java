package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.LeaveAttachmentResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.LeaveAttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/leave-attachments")
@Tag(name = "Pièces Jointes aux Congés", description = "Endpoints pour la gestion des pièces jointes aux demandes de congé")
public class LeaveAttachmentController {

    @Autowired
    private LeaveAttachmentService leaveAttachmentService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Ajouter une pièce jointe à une demande de congé", description = "Ajoute une ou plusieurs pièces jointes à une demande de congé existante")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<LeaveAttachmentResponse>>> addAttachmentsToLeave(
            @RequestParam Long leaveId,
            @RequestParam List<MultipartFile> files,
            @RequestParam(required = false) String description,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<LeaveAttachmentResponse> attachments = leaveAttachmentService.addAttachmentsToLeave(leaveId, files, description, username);

            auditLogService.logAction(
                    username,
                    "ADD_LEAVE_ATTACHMENTS",
                    "LeaveAttachment",
                    null,
                    null,
                    files.size() + " pièce(s) jointe(s) ajoutée(s) à la demande de congé " + leaveId,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    files.size() + " pièce(s) jointe(s) ajoutée(s) avec succès",
                    attachments
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du traitement des fichiers: " + e.getMessage(), "FILE_PROCESSING_FAILED")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'ajout des pièces jointes: " + e.getMessage(), "ATTACHMENT_ADD_FAILED")
            );
        }
    }

    @Operation(summary = "Lister les pièces jointes d'une demande de congé", description = "Récupère la liste des pièces jointes pour une demande de congé spécifique")
    @GetMapping("/leave/{leaveId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveAttachmentResponse>>> getAttachmentsByLeave(
            @PathVariable Long leaveId,
            HttpServletRequest request) {
        try {
            List<LeaveAttachmentResponse> attachments = leaveAttachmentService.getAttachmentsByLeave(leaveId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_ATTACHMENTS",
                    "LeaveAttachment",
                    null,
                    null,
                    "Liste des pièces jointes pour la demande de congé " + leaveId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Pièces jointes de la demande de congé récupérées avec succès",
                    attachments
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pièces jointes: " + e.getMessage(), "ATTACHMENT_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Télécharger une pièce jointe", description = "Télécharge une pièce jointe spécifique")
    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable Long id, HttpServletRequest request) {
        try {
            LeaveAttachmentResponse attachment = leaveAttachmentService.getAttachmentById(id)
                    .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));

            byte[] fileBytes = leaveAttachmentService.downloadAttachment(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData(attachment.getName(), attachment.getOriginalFileName());
            headers.setContentLength(fileBytes.length);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DOWNLOAD_LEAVE_ATTACHMENT",
                    "LeaveAttachment",
                    attachment.getId(),
                    null,
                    "Pièce jointe téléchargée: " + attachment.getOriginalFileName(),
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Supprimer une pièce jointe", description = "Supprime une pièce jointe d'une demande de congé")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            LeaveAttachmentResponse attachment = leaveAttachmentService.getAttachmentById(id)
                    .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));

            leaveAttachmentService.deleteAttachment(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_LEAVE_ATTACHMENT",
                    "LeaveAttachment",
                    id,
                    null,
                    "Pièce jointe supprimée: " + attachment.getOriginalFileName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pièce jointe supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de la pièce jointe: " + e.getMessage(), "ATTACHMENT_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une pièce jointe par ID", description = "Récupère les détails d'une pièce jointe spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<LeaveAttachmentResponse>> getAttachmentById(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            return leaveAttachmentService.getAttachmentById(id)
                    .map(attachment -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_LEAVE_ATTACHMENT",
                                "LeaveAttachment",
                                attachment.getId(),
                                null,
                                "Pièce jointe consultée: " + attachment.getOriginalFileName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Pièce jointe trouvée", attachment));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la pièce jointe: " + e.getMessage(), "ATTACHMENT_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pièces jointes obligatoires pour une demande de congé", description = "Récupère les pièces jointes marquées comme obligatoires pour une demande de congé")
    @GetMapping("/leave/{leaveId}/required")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveAttachmentResponse>>> getRequiredAttachmentsByLeave(
            @PathVariable Long leaveId,
            HttpServletRequest request) {
        try {
            List<LeaveAttachmentResponse> attachments = leaveAttachmentService.getRequiredAttachmentsByLeave(leaveId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_REQUIRED_LEAVE_ATTACHMENTS",
                    "LeaveAttachment",
                    null,
                    null,
                    "Pièces jointes obligatoires pour la demande de congé " + leaveId + " récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Pièces jointes obligatoires récupérées avec succès",
                    attachments
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pièces jointes obligatoires: " + e.getMessage(), "REQUIRED_ATTACHMENTS_FAILED")
            );
        }
    }

    @Operation(summary = "Marquer une pièce jointe comme obligatoire", description = "Marque une pièce jointe comme obligatoire pour une demande de congé")
    @PostMapping("/{id}/mark-required")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<LeaveAttachmentResponse>> markAttachmentAsRequired(
            @PathVariable Long id,
            @RequestParam boolean isRequired,
            HttpServletRequest request) {
        try {
            LeaveAttachmentResponse attachment = leaveAttachmentService.markAttachmentAsRequired(id, isRequired);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "MARK_ATTACHMENT_REQUIRED",
                    "LeaveAttachment",
                    attachment.getId(),
                    null,
                    "Pièce jointe marquée comme " + (isRequired ? "obligatoire" : "non obligatoire") + ": " + attachment.getOriginalFileName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Pièce jointe marquée comme " + (isRequired ? "obligatoire" : "non obligatoire") + " avec succès",
                    attachment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du marquage de la pièce jointe: " + e.getMessage(), "MARK_ATTACHMENT_FAILED")
            );
        }
    }
}
