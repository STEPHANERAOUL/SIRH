package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Signature;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SignatureRepository extends JpaRepository<Signature, Long> {

    // Trouver les signatures par type de document et ID du document
    List<Signature> findByDocumentTypeAndDocumentId(String documentType, Long documentId);

    // Trouver les signatures par utilisateur
    List<Signature> findByUserId(Long userId);

    // Trouver les signatures en attente pour un utilisateur (ex: documents à signer)
    @Query("SELECT s FROM Signature s WHERE s.userId = :userId AND s.documentType = :documentType AND s.documentId IN :documentIds")
    List<Signature> findPendingSignaturesForUser(
            @Param("userId") Long userId,
            @Param("documentType") String documentType,
            @Param("documentIds") List<Long> documentIds);

    // Trouver les signatures par type de document
    List<Signature> findByDocumentType(String documentType);

    // Trouver les signatures par date de signature
    List<Signature> findBySignedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les signatures par statut de validité
    List<Signature> findByIsValid(boolean isValid);

    // Trouver les signatures par certificat
    List<Signature> findByCertificateId(String certificateId);

    // Compter les signatures par utilisateur
    @Query("SELECT s.userId, COUNT(s) as count FROM Signature s GROUP BY s.userId")
    List<Object[]> countSignaturesByUser();

    // Compter les signatures par type de document
    @Query("SELECT s.documentType, COUNT(s) as count FROM Signature s GROUP BY s.documentType")
    List<Object[]> countSignaturesByDocumentType();

    // Trouver les signatures avec pagination
    Page<Signature> findByUserId(Long userId, Pageable pageable);

    // Trouver les signatures par type de document avec pagination
    Page<Signature> findByDocumentType(String documentType, Pageable pageable);

    List<Signature> findPendingSignaturesForUser(Long id);
}
