package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.response.LeaveAttachmentResponse;
import com.todayholding.sirh.model.Leave;
import com.todayholding.sirh.model.LeaveAttachment;
import com.todayholding.sirh.repository.LeaveAttachmentRepository;
import com.todayholding.sirh.repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveAttachmentService {

    @Autowired
    private LeaveAttachmentRepository leaveAttachmentRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Ajoute des pièces jointes à une demande de congé.
     */
    @Transactional
    public List<LeaveAttachmentResponse> addAttachmentsToLeave(
            Long leaveId, List<MultipartFile> files, String description, String createdBy) throws IOException {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Demande de congé non trouvée"));

        List<LeaveAttachment> attachments = files.stream()
                .map(file -> {
                    try {
                        // Upload du fichier
                        String filePath = documentService.uploadLeaveAttachment(file, leaveId);

                        LeaveAttachment attachment = LeaveAttachment.builder()
                                .leaveId(leaveId)
                                .fileName(file.getOriginalFilename())
                                .filePath(filePath)
                                .fileSize(file.getSize())
                                .contentType(file.getContentType())
                                .description(description)
                                .isRequired(false)
                                .createdAt(LocalDateTime.now())
                                .createdBy(createdBy)
                                .build();

                        return attachment;
                    } catch (IOException e) {
                        throw new RuntimeException("Erreur lors de l'upload du fichier: " + e.getMessage());
                    }
                })
                .collect(Collectors.toList());

        List<LeaveAttachment> savedAttachments = leaveAttachmentRepository.saveAll(attachments);

        auditLogService.logAction(
                createdBy,
                "ADD_LEAVE_ATTACHMENTS",
                "LeaveAttachment",
                null,
                null,
                files.size() + " pièce(s) jointe(s) ajoutée(s) à la demande de congé " + leaveId,
                null
        );

        return savedAttachments.stream()
                .map(this::mapToLeaveAttachmentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les pièces jointes d'une demande de congé.
     */
    public List<LeaveAttachmentResponse> getAttachmentsByLeave(Long leaveId) {
        return leaveAttachmentRepository.findByLeaveId(leaveId).stream()
                .map(this::mapToLeaveAttachmentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère une pièce jointe par son ID.
     */
    public LeaveAttachmentResponse getAttachmentById(Long id) {
        LeaveAttachment attachment = leaveAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));
        return mapToLeaveAttachmentResponse(attachment);
    }

    /**
     * Télécharge une pièce jointe.
     */
    public byte[] downloadAttachment(Long id) throws IOException {
        LeaveAttachment attachment = leaveAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));
        return documentService.downloadLeaveAttachment(attachment.getFilePath());
    }

    /**
     * Supprime une pièce jointe.
     */
    @Transactional
    public void deleteAttachment(Long id) {
        LeaveAttachment attachment = leaveAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));

        // Supprimer le fichier du stockage
        try {
            documentService.deleteLeaveAttachment(attachment.getFilePath());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la suppression du fichier: " + e.getMessage());
        }

        leaveAttachmentRepository.delete(attachment);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_LEAVE_ATTACHMENT",
                "LeaveAttachment",
                id,
                null,
                "Pièce jointe supprimée: " + attachment.getFileName(),
                null
        );
    }

    /**
     * Récupère les pièces jointes obligatoires pour une demande de congé.
     */
    public List<LeaveAttachmentResponse> getRequiredAttachmentsByLeave(Long leaveId) {
        return leaveAttachmentRepository.findByLeaveIdAndIsRequiredTrue(leaveId).stream()
                .map(this::mapToLeaveAttachmentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Marque une pièce jointe comme obligatoire.
     */
    @Transactional
    public LeaveAttachmentResponse markAttachmentAsRequired(Long id, boolean isRequired) {
        LeaveAttachment attachment = leaveAttachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pièce jointe non trouvée"));

        attachment.setRequired(isRequired);
        attachment.setUpdatedAt(LocalDateTime.now());
        attachment.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        LeaveAttachment updatedAttachment = leaveAttachmentRepository.save(attachment);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "MARK_ATTACHMENT_REQUIRED",
                "LeaveAttachment",
                updatedAttachment.getId(),
                null,
                "Pièce jointe marquée comme " + (isRequired ? "obligatoire" : "non obligatoire") + ": " + updatedAttachment.getFileName(),
                null
        );

        return mapToLeaveAttachmentResponse(updatedAttachment);
    }

    /**
     * Convertit une entité LeaveAttachment en LeaveAttachmentResponse.
     */
    private LeaveAttachmentResponse mapToLeaveAttachmentResponse(LeaveAttachment attachment) {
        return LeaveAttachmentResponse.builder()
                .id(attachment.getId())
                .leaveId(attachment.getLeaveId())
                .fileName(attachment.getFileName())
                .filePath(attachment.getFilePath())
                .fileSize(attachment.getFileSize())
                .contentType(attachment.getContentType())
                .description(attachment.getDescription())
                .isRequired(attachment.isRequired())
                .fileUrl(documentService.getFileUrl(attachment.getFilePath()))
                .createdAt(attachment.getCreatedAt())
                .createdBy(attachment.getCreatedBy())
                .updatedAt(attachment.getUpdatedAt())
                .updatedBy(attachment.getUpdatedBy())
                .build();
    }
}
