package com.todayholding.sirh.security;

import com.todayholding.sirh.model.AuditLog;
import com.todayholding.sirh.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service pour la journalisation des événements de sécurité.
 * Enregistre les actions sensibles dans la base de données.
 */
@Component
public class SecurityAuditLogger {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private HttpServletRequest request;

    /**
     * Journalise une action de sécurité.
     */
    @Async
    public void logSecurityEvent(
            String username,
            String action,
            String entityType,
            Long entityId,
            String oldValue,
            String newValue,
            String details) {

        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setCreatedAt(LocalDateTime.now());

        // Récupérer l'adresse IP
        String ipAddress = getClientIP();
        auditLog.setIpAddress(ipAddress);

        // Récupérer l'utilisateur
        if (username != null) {
            auditLog.setCreatedBy(username);
        } else {
            auditLog.setCreatedBy("ANONYMOUS");
        }

        // Ajouter les détails
        if (details != null) {
            auditLog.setMetadata(details);
        }

        // Sauvegarder le journal
        auditLogRepository.save(auditLog);
    }

    /**
     * Journalise une tentative de connexion.
     */
    @Async
    public void logLoginAttempt(String username, boolean success, String failureReason) {
        String action = success ? "LOGIN_SUCCESS" : "LOGIN_FAILURE";
        String details = success ? "Connexion réussie" : "Échec de la connexion: " + failureReason;

        logSecurityEvent(
                username,
                action,
                "Auth",
                null,
                null,
                null,
                details
        );
    }

    /**
     * Journalise une tentative d'accès refusée.
     */
    @Async
    public void logAccessDenied(String username, String resource, String method) {
        logSecurityEvent(
                username,
                "ACCESS_DENIED",
                "Auth",
                null,
                null,
                null,
                "Accès refusé à " + resource + " avec la méthode " + method
        );
    }

    /**
     * Journalise une modification de mot de passe.
     */
    @Async
    public void logPasswordChange(String username, boolean success) {
        String action = success ? "PASSWORD_CHANGE_SUCCESS" : "PASSWORD_CHANGE_FAILURE";
        String details = success ? "Changement de mot de passe réussi" : "Échec du changement de mot de passe";

        logSecurityEvent(
                username,
                action,
                "User",
                null,
                null,
                null,
                details
        );
    }

    /**
     * Journalise une modification de rôle.
     */
    @Async
    public void logRoleChange(String username, String targetUsername, String roleName, boolean added) {
        String action = added ? "ROLE_ADD" : "ROLE_REMOVE";
        String details = (added ? "Ajout" : "Retrait") + " du rôle " + roleName +
                " à l'utilisateur " + targetUsername + " par " + username;

        logSecurityEvent(
                username,
                action,
                "Role",
                null,
                null,
                null,
                details
        );
    }

    /**
     * Journalise une modification de permission.
     */
    @Async
    public void logPermissionChange(String username, String roleName, String permissionName, boolean added) {
        String action = added ? "PERMISSION_ADD" : "PERMISSION_REMOVE";
        String details = (added ? "Ajout" : "Retrait") + " de la permission " + permissionName +
                " au rôle " + roleName + " par " + username;

        logSecurityEvent(
                username,
                action,
                "Permission",
                null,
                null,
                null,
                details
        );
    }

    /**
     * Récupère l'adresse IP du client.
     */
    private String getClientIP() {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0];
        }
        return request.getRemoteAddr();
    }
}