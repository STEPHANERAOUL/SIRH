package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.DocumentRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.DocumentResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@Tag(name = "Documents", description = "Endpoints pour la gestion des documents")
public class DocumentController {
    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Télécharger un document", description = "Télécharge un nouveau document pour un employé ou utilisateur")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long userId,
            @RequestParam String category,
            @RequestParam(required = false) String description,
            @RequestParam(required = false, defaultValue = "false") boolean isPublic,
            @RequestParam(required = false) MultipartFile file,
            HttpServletRequest request) {
        try {
            DocumentRequest documentRequest = new DocumentRequest();
            documentRequest.setCategory(category);
            documentRequest.setDescription(description);
            documentRequest.setEmployeeId(employeeId);
            documentRequest.setUserId(userId);
            documentRequest.setPublic(isPublic);
            documentRequest.setFile(file);

            String username = request.getUserPrincipal().getName();
            DocumentResponse response = documentService.uploadDocument(documentRequest, file, username);

            auditLogService.logAction(
                    username,
                    "UPLOAD_DOCUMENT",
                    "Document",
                    response.getId(),
                    null,
                    "Document téléchargé: " + response.getName() + " (catégorie: " + category + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Document téléchargé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du téléchargement du document: " + e.getMessage(), "DOCUMENT_UPLOAD_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les documents", description = "Récupère la liste de tous les documents avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> getAllDocuments(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<DocumentResponse> documents = documentService.getAllDocuments(
                    employeeId, userId, category, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_DOCUMENTS",
                    "Document",
                    null,
                    null,
                    "Liste des documents récupérée (employé: " + employeeId + ", utilisateur: " + userId +
                            ", catégorie: " + category + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des documents récupérée avec succès", documents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des documents: " + e.getMessage(), "DOCUMENT_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un document par ID", description = "Récupère les détails d'un document spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocumentById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return documentService.getDocumentById(id)
                    .map(document -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_DOCUMENT",
                                "Document",
                                document.getId(),
                                null,
                                "Document consulté: " + document.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Document trouvé", document));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du document: " + e.getMessage(), "DOCUMENT_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Télécharger un document", description = "Télécharge le fichier d'un document")
    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            DocumentResponse document = documentService.getDocumentById(id)
                    .orElseThrow(() -> new RuntimeException("Document non trouvé"));

            byte[] fileBytes = documentService.downloadDocument(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData(document.getName(), document.getOriginalFileName());
            headers.setContentLength(fileBytes.length);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DOWNLOAD_DOCUMENT",
                    "Document",
                    document.getId(),
                    null,
                    "Document téléchargé: " + document.getName(),
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Supprimer un document", description = "Supprime un document")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            DocumentResponse document = documentService.getDocumentById(id)
                    .orElseThrow(() -> new RuntimeException("Document non trouvé"));

            documentService.deleteDocument(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_DOCUMENT",
                    "Document",
                    id,
                    null,
                    "Document supprimé: " + document.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Document supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du document: " + e.getMessage(), "DOCUMENT_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les documents par employé", description = "Récupère les documents pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> getDocumentsByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<DocumentResponse> documents = documentService.getDocumentsByEmployee(employeeId, category, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_DOCUMENTS_BY_EMPLOYEE",
                    "Document",
                    null,
                    null,
                    "Liste des documents pour l'employé " + employeeId + " (catégorie: " + category + ") récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Documents de l'employé récupérés avec succès", documents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des documents de l'employé: " + e.getMessage(), "DOCUMENTS_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les documents par catégorie", description = "Récupère les documents pour une catégorie spécifique")
    @GetMapping("/category/{category}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> getDocumentsByCategory(
            @PathVariable String category,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<DocumentResponse> documents = documentService.getDocumentsByCategory(category, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_DOCUMENTS_BY_CATEGORY",
                    "Document",
                    null,
                    null,
                    "Liste des documents de catégorie " + category + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Documents par catégorie récupérés avec succès", documents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des documents par catégorie: " + e.getMessage(), "DOCUMENTS_BY_CATEGORY_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des documents", description = "Recherche des documents par nom ou description")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> searchDocuments(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<DocumentResponse> documents = documentService.searchDocuments(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_DOCUMENTS",
                    "Document",
                    null,
                    null,
                    "Recherche de documents avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", documents));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de documents: " + e.getMessage(), "DOCUMENT_SEARCH_FAILED")
            );
        }
    }
}