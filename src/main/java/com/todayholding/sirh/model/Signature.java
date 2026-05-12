package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "signatures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Signature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType; // Ex: "CONTRACT", "LEAVE_REQUEST", "PAYROLL"

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "reason", nullable = false, length = 255)
    private String reason;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "signature_type", nullable = false, length = 20)
    private String signatureType; // ELECTRONIC, IMAGE, DIGITAL

    @Column(name = "certificate_id", length = 100)
    private String certificateId; // ID du certificat de signature

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "signed_at", nullable = false)
    @CreationTimestamp
    private LocalDateTime signedAt;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "signature_data", columnDefinition = "TEXT")
    private String signatureData; // Données de la signature (base64 pour les images)

    @Column(name = "is_valid", nullable = false)
    @Builder.Default
    private boolean isValid = true;

    @Column(name = "verified_at")
    @UpdateTimestamp
    private LocalDateTime verifiedAt;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    // Relation avec l'utilisateur (optionnelle, pour éviter les boucles)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}
