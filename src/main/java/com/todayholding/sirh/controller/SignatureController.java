package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.SignatureRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.SignatureResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.SignatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/signatures")
@Tag(name = "Signatures Électroniques", description = "Endpoints pour la gestion des signatures électroniques")
public class SignatureController {

    @Autowired
    private SignatureService signatureService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Signer un document électroniquement", description = "Applique une signature électronique à un document (contrat, demande de congé, etc.)")
    @PostMapping("/sign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<SignatureResponse>> signDocument(
            @Valid @RequestBody SignatureRequest signatureRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            SignatureResponse response = signatureService.signDocument(signatureRequest, username);

            auditLogService.logAction(
                    username,
                    "SIGN_DOCUMENT",
                    "Signature",
                    response.getId(),
                    null,
                    "Document signé: " + response.getDocumentType() + " (ID: " + response.getDocumentId() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Document signé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la signature du document: " + e.getMessage(), "DOCUMENT_SIGN_FAILED")
            );
        }
    }

    @Operation(summary = "Télécharger un document signé", description = "Télécharge un document avec sa signature électronique")
    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<byte[]> downloadSignedDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            SignatureResponse signature = signatureService.getSignatureById(id)
                    .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

            byte[] documentBytes = signatureService.downloadSignedDocument(id);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData(
                    "signed_document_" + id,
                    "signed_" + signature.getDocumentType() + "_" + signature.getDocumentId() + ".pdf"
            );
            headers.setContentLength(documentBytes.length);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DOWNLOAD_SIGNED_DOCUMENT",
                    "Signature",
                    id,
                    null,
                    "Document signé téléchargé: " + signature.getDocumentType() + " (ID: " + signature.getDocumentId() + ")",
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(documentBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Lister les signatures d'un utilisateur", description = "Récupère la liste des signatures électroniques d'un utilisateur")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<List<SignatureResponse>>> getSignaturesByUser(
            @PathVariable Long userId,
            HttpServletRequest request) {
        try {
            List<SignatureResponse> signatures = signatureService.getSignaturesByUser(userId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SIGNATURES_BY_USER",
                    "Signature",
                    null,
                    null,
                    "Liste des signatures de l'utilisateur " + userId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Signatures de l'utilisateur récupérées avec succès",
                    signatures
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des signatures: " + e.getMessage(), "SIGNATURES_BY_USER_FAILED")
            );
        }
    }

    @Operation(summary = "Lister les signatures d'un document", description = "Récupère la liste des signatures électroniques pour un document spécifique")
    @GetMapping("/document/{documentType}/{documentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<SignatureResponse>>> getSignaturesByDocument(
            @PathVariable String documentType,
            @PathVariable Long documentId,
            HttpServletRequest request) {
        try {
            List<SignatureResponse> signatures = signatureService.getSignaturesByDocument(documentType, documentId);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SIGNATURES_BY_DOCUMENT",
                    "Signature",
                    null,
                    null,
                    "Liste des signatures pour le document " + documentType + " (ID: " + documentId + ") récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Signatures du document récupérées avec succès",
                    signatures
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des signatures du document: " + e.getMessage(), "SIGNATURES_BY_DOCUMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier l'intégrité d'une signature", description = "Vérifie l'intégrité d'une signature électronique")
    @GetMapping("/{id}/verify")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifySignature(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            Map<String, Object> verificationResult = signatureService.verifySignature(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VERIFY_SIGNATURE",
                    "Signature",
                    id,
                    null,
                    "Vérification de l'intégrité de la signature " + id + " effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification de la signature effectuée avec succès",
                    verificationResult
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la signature: " + e.getMessage(), "SIGNATURE_VERIFICATION_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer une signature", description = "Supprime une signature électronique")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Void>> deleteSignature(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            SignatureResponse signature = signatureService.getSignatureById(id)
                    .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

            signatureService.deleteSignature(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_SIGNATURE",
                    "Signature",
                    id,
                    null,
                    "Signature supprimée: " + signature.getDocumentType() + " (ID: " + signature.getDocumentId() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Signature supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de la signature: " + e.getMessage(), "SIGNATURE_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Télécharger un certificat de signature", description = "Télécharge le certificat de signature électronique")
    @GetMapping("/{id}/certificate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<byte[]> downloadSignatureCertificate(@PathVariable Long id, HttpServletRequest request) {
        try {
            SignatureResponse signature = signatureService.getSignatureById(id)
                    .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

            byte[] certificateBytes = signatureService.downloadSignatureCertificate(id);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData(
                    "signature_certificate_" + id,
                    "certificate_" + signature.getDocumentType() + "_" + signature.getDocumentId() + ".p7s"
            );
            headers.setContentLength(certificateBytes.length);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DOWNLOAD_SIGNATURE_CERTIFICATE",
                    "Signature",
                    id,
                    null,
                    "Certificat de signature téléchargé: " + signature.getDocumentType() + " (ID: " + signature.getDocumentId() + ")",
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(certificateBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Signer avec une image de signature", description = "Applique une signature sous forme d'image à un document")
    @PostMapping("/sign-with-image")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<SignatureResponse>> signWithImage(
            @RequestParam Long documentId,
            @RequestParam String documentType,
            @RequestParam MultipartFile signatureImage,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            SignatureResponse response = signatureService.signWithImage(
                    documentId, documentType, signatureImage, username
            );

            auditLogService.logAction(
                    username,
                    "SIGN_WITH_IMAGE",
                    "Signature",
                    response.getId(),
                    null,
                    "Document signé avec une image: " + documentType + " (ID: " + documentId + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Document signé avec une image avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la signature avec une image: " + e.getMessage(), "SIGN_WITH_IMAGE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les signatures en attente", description = "Récupère la liste des documents en attente de signature pour l'utilisateur connecté")
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<SignatureResponse>>> getPendingSignatures(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<SignatureResponse> pendingSignatures = signatureService.getPendingSignatures(username);

            auditLogService.logAction(
                    username,
                    "VIEW_PENDING_SIGNATURES",
                    "Signature",
                    null,
                    null,
                    "Liste des signatures en attente récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Signatures en attente récupérées avec succès",
                    pendingSignatures
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des signatures en attente: " + e.getMessage(), "PENDING_SIGNATURES_FAILED")
            );
        }
    }
}