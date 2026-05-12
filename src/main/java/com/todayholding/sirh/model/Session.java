package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false, unique = true, length = 255)
    private String sessionId; // ID unique de la session (ex: ID de session Spring Security)

    @Column(name = "user_id", nullable = false)
    private Long userId; // ID de l'utilisateur associé à la session

    @Column(name = "username", nullable = false, length = 50)
    private String username; // Nom d'utilisateur (pour référence rapide)

    @Column(name = "ip_address", length = 45)
    private String ipAddress; // Adresse IP du client

    @Column(name = "user_agent", length = 500)
    private String userAgent; // Agent utilisateur (navigateur, appareil)

    @Column(name = "device_type", length = 50)
    private String deviceType; // Type de device (DESKTOP, MOBILE, TABLET)

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true; // Statut de la session

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt; // Date de création de la session

    @Column(name = "last_activity_at")
    @UpdateTimestamp
    private LocalDateTime lastActivityAt; // Dernière activité sur la session

    @Column(name = "expiry_time", nullable = false)
    private LocalDateTime expiryTime; // Date d'expiration de la session

    @Column(name = "created_by", length = 50)
    private String createdBy; // Qui a créé la session (généralement "SYSTEM")

    @Column(name = "terminated_at")
    private LocalDateTime terminatedAt; // Date de terminaison de la session

    @Column(name = "terminated_by", length = 50)
    private String terminatedBy; // Qui a terminé la session

    @Column(name = "termination_reason", length = 255)
    private String terminationReason; // Raison de la terminaison (ex: "Déconnexion manuelle", "Timeout")

    // Relation avec l'utilisateur (optionnelle, pour éviter les boucles)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    // Méthode pour vérifier si la session est expirée
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryTime);
    }

    // Méthode pour vérifier si la session est active
    public boolean isActiveSession() {
        return isActive && !isExpired();
    }
}
