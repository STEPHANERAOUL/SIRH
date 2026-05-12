package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.SignatureRequest;
import com.todayholding.sirh.dto.response.SignatureResponse;
import com.todayholding.sirh.model.Signature;
import com.todayholding.sirh.repository.SignatureRepository;
import com.todayholding.sirh.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SignatureService {

    @Autowired
    private SignatureRepository signatureRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Signer un document électroniquement.
     */
    @Transactional
    public SignatureResponse signDocument(SignatureRequest signatureRequest, String username) {
        // Récupérer l'utilisateur
        var user = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Créer la signature
        Signature signature = Signature.builder()
                .documentType(signatureRequest.getDocumentType())
                .documentId(signatureRequest.getDocumentId())
                .reason(signatureRequest.getReason())
                .description(signatureRequest.getDescription())
                .signatureType(signatureRequest.getSignatureType())
                .certificateId(signatureRequest.getCertificateId())
                .userId(user.getId())
                .signedAt(LocalDateTime.now())
                .ipAddress(SecurityUtils.getClientIP())
                .userAgent(SecurityUtils.getUserAgent())
                .isValid(true)
                .build();

        // Sauvegarder la signature
        Signature savedSignature = signatureRepository.save(signature);

        // Mettre à jour le document avec la signature
        documentService.markDocumentAsSigned(
                signatureRequest.getDocumentType(),
                signatureRequest.getDocumentId(),
                savedSignature.getId()
        );

        // Retourner la réponse
        return mapToSignatureResponse(savedSignature);
    }

    /**
     * Signer un document avec une image de signature.
     */
    @Transactional
    public SignatureResponse signWithImage(
            Long documentId,
            String documentType,
            MultipartFile signatureImage,
            String username) throws IOException {
        // Récupérer l'utilisateur
        var user = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Lire les données de l'image
        byte[] imageBytes = signatureImage.getBytes();
        String base64Image = java.util.Base64.getEncoder().encodeToString(imageBytes);

        // Créer la signature
        Signature signature = Signature.builder()
                .documentType(documentType)
                .documentId(documentId)
                .reason("Signature avec image")
                .description("Signature appliquée via une image")
                .signatureType("IMAGE")
                .signatureData(base64Image)
                .userId(user.getId())
                .signedAt(LocalDateTime.now())
                .ipAddress(SecurityUtils.getClientIP())
                .userAgent(SecurityUtils.getUserAgent())
                .isValid(true)
                .build();

        // Sauvegarder la signature
        Signature savedSignature = signatureRepository.save(signature);

        // Mettre à jour le document avec la signature
        documentService.markDocumentAsSigned(documentType, documentId, savedSignature.getId());

        // Retourner la réponse
        return mapToSignatureResponse(savedSignature);
    }

    /**
     * Récupérer une signature par son ID.
     */
    public Optional<SignatureResponse> getSignatureById(Long id) {
        return signatureRepository.findById(id)
                .map(this::mapToSignatureResponse);
    }

    /**
     * Récupérer les signatures d'un utilisateur.
     */
    public List<SignatureResponse> getSignaturesByUser(Long userId) {
        return signatureRepository.findByUserId(userId).stream()
                .map(this::mapToSignatureResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les signatures d'un document.
     */
    public List<SignatureResponse> getSignaturesByDocument(String documentType, Long documentId) {
        return signatureRepository.findByDocumentTypeAndDocumentId(documentType, documentId).stream()
                .map(this::mapToSignatureResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les signatures en attente pour un utilisateur.
     */
    public List<SignatureResponse> getPendingSignatures(String username) {
        // Récupérer l'utilisateur
        var user = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer les documents en attente de signature pour cet utilisateur
        // (Ex: contrats, demandes de congé, etc.)
        List<Signature> pendingSignatures = signatureRepository.findPendingSignaturesForUser(user.getId());

        return pendingSignatures.stream()
                .map(this::mapToSignatureResponse)
                .collect(Collectors.toList());
    }

    /**
     * Vérifier l'intégrité d'une signature.
     */
    public Map<String, Object> verifySignature(Long id) {
        Signature signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

        // Vérifier l'intégrité (ex: vérifier le certificat, la date, etc.)
        boolean isValid = signature.isValid();
        // Ajouter d'autres vérifications si nécessaire (ex: vérification du certificat)

        return Map.of(
                "id", signature.getId(),
                "isValid", isValid,
                "documentType", signature.getDocumentType(),
                "documentId", signature.getDocumentId(),
                "signedAt", signature.getSignedAt(),
                "userId", signature.getUserId(),
                "verificationDate", LocalDateTime.now()
        );
    }

    /**
     * Supprimer une signature.
     */
    @Transactional
    public void deleteSignature(Long id) {
        Signature signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

        // Mettre à jour le document pour retirer la signature
        documentService.unmarkDocumentAsSigned(signature.getDocumentType(), signature.getDocumentId());

        signatureRepository.delete(signature);
    }

    /**
     * Télécharger un document signé.
     */
    public byte[] downloadSignedDocument(Long id) {
        Signature signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

        // Récupérer le document depuis le service de documents
        return documentService.downloadDocument(
                signature.getDocumentType(),
                signature.getDocumentId()
        );
    }

    /**
     * Télécharger le certificat de signature.
     */
    public byte[] downloadSignatureCertificate(Long id) {
        Signature signature = signatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Signature non trouvée"));

        if (signature.getCertificateId() == null) {
            throw new RuntimeException("Aucun certificat associé à cette signature");
        }

        // Récupérer le certificat (ex: depuis un stockage de fichiers)
        return documentService.downloadCertificate(signature.getCertificateId());
    }

    /**
     * Convertir une entité Signature en SignatureResponse.
     */
    private SignatureResponse mapToSignatureResponse(Signature signature) {
        var user = userService.getUserById(signature.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return SignatureResponse.builder()
                .id(signature.getId())
                .documentType(signature.getDocumentType())
                .documentId(signature.getDocumentId())
                .reason(signature.getReason())
                .description(signature.getDescription())
                .signatureType(signature.getSignatureType())
                .certificateId(signature.getCertificateId())
                .userId(signature.getUserId())
                .username(user.getUsername())
                .userFullName(user.getFirstName() + " " + user.getLastName())
                .signedAt(signature.getSignedAt())
                .ipAddress(signature.getIpAddress())
                .userAgent(signature.getUserAgent())
                .signatureData(signature.getSignatureData())
                .isValid(signature.isValid())
                .verifiedAt(signature.getVerifiedAt())
                .build();
    }
}