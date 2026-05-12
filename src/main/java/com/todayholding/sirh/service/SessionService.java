package com.todayholding.sirh.service;

import com.todayholding.sirh.model.Session;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.SessionRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SessionService {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionRegistry sessionRegistry;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Récupère toutes les sessions actives.
     */
    public List<Map<String, Object>> getAllActiveSessions() {
        return sessionRepository.findByExpiryTimeAfter(LocalDateTime.now()).stream()
                .map(this::mapToSessionMap)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les sessions d'un utilisateur.
     */
    public List<Map<String, Object>> getSessionsByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return sessionRepository.findByUserIdAndExpiryTimeAfter(user.getId(), LocalDateTime.now()).stream()
                .map(this::mapToSessionMap)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les sessions d'un utilisateur par ID.
     */
    public List<Map<String, Object>> getSessionsByUserId(Long userId) {
        return sessionRepository.findByUserIdAndExpiryTimeAfter(userId, LocalDateTime.now()).stream()
                .map(this::mapToSessionMap)
                .collect(Collectors.toList());
    }

    /**
     * Déconnecte une session spécifique.
     */
    @Transactional
    public void logoutSession(String sessionId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Session session = sessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        if (!session.getUserId().equals(user.getId())) {
            throw new RuntimeException("Cette session n'appartient pas à l'utilisateur spécifié");
        }

        // Invalider la session dans Spring Security
        sessionRegistry.getSessionInformation(sessionId).expireNow();

        // Supprimer la session de la base de données
        sessionRepository.delete(session);

        auditLogService.logAction(
                username,
                "LOGOUT_SESSION",
                "Session",
                session.getId(),
                null,
                "Session déconnectée: " + sessionId,
                null
        );
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur sauf une.
     */
    @Transactional
    public void logoutOtherSessions(String username, String currentSessionId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Session> sessions = (List<Session>) sessionRepository.findByUserIdAndExpiryTimeAfter(user.getId(), LocalDateTime.now());

        for (Session session : sessions) {
            if (!session.getSessionId().equals(currentSessionId)) {
                // Invalider la session dans Spring Security
                sessionRegistry.getSessionInformation(session.getSessionId()).expireNow();

                // Supprimer la session de la base de données
                sessionRepository.delete(session);

                auditLogService.logAction(
                        username,
                        "LOGOUT_OTHER_SESSION",
                        "Session",
                        session.getId(),
                        null,
                        "Session déconnectée (autre que la session actuelle): " + session.getSessionId(),
                        null
                );
            }
        }
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur.
     */
    @Transactional
    public void logoutAllSessions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Session> sessions = (List<Session>) sessionRepository.findByUserIdAndExpiryTimeAfter(user.getId(), LocalDateTime.now());

        for (Session session : sessions) {
            // Invalider la session dans Spring Security
            sessionRegistry.getSessionInformation(session.getSessionId()).expireNow();

            // Supprimer la session de la base de données
            sessionRepository.delete(session);

            auditLogService.logAction(
                    username,
                    "LOGOUT_ALL_SESSIONS",
                    "Session",
                    session.getId(),
                    null,
                    "Session déconnectée (toutes les sessions): " + session.getSessionId(),
                    null
            );
        }
    }

    /**
     * Récupère le nombre de sessions actives.
     */
    public long getActiveSessionCount() {
        return sessionRepository.countByExpiryTimeAfter(LocalDateTime.now());
    }

    /**
     * Récupère les statistiques des sessions.
     */
    public Map<String, Object> getSessionStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalSessions = sessionRepository.count();
        long activeSessions = sessionRepository.countByExpiryTimeAfter(LocalDateTime.now());

        // Statistiques par utilisateur
        Map<String, Long> sessionsByUser = sessionRepository.countByUserIdAndExpiryTimeAfter(LocalDateTime.now())
                .stream()
                .collect(Collectors.toMap(
                        entry -> userRepository.findById(entry.getUserId())
                                .map(user -> user.getUsername())
                                .orElse("UNKNOWN"),
                        Map.Entry::getValue
                ));

        // Statistiques par device
        Map<String, Long> sessionsByDevice = sessionRepository.countByDeviceTypeAndExpiryTimeAfter(LocalDateTime.now());

        stats.put("totalSessions", totalSessions);
        stats.put("activeSessions", activeSessions);
        stats.put("sessionsByUser", sessionsByUser);
        stats.put("sessionsByDevice", sessionsByDevice);

        return stats;
    }

    /**
     * Envoie un message de test à une session.
     */
    public void sendTestMessageToSession(String sessionId, String message) {
        // En production, utiliser WebSocketService pour envoyer un message
        // Exemple: webSocketService.sendMessageToSession(sessionId, message);
    }

    /**
     * Convertit une entité Session en Map pour la réponse.
     */
    private Map<String, Object> mapToSessionMap(Session session) {
        User user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put("id", session.getId());
        sessionMap.put("sessionId", session.getSessionId());
        sessionMap.put("userId", session.getUserId());
        sessionMap.put("username", user.getUsername());
        sessionMap.put("userName", user.getFirstName() + " " + user.getLastName());
        sessionMap.put("ipAddress", session.getIpAddress());
        sessionMap.put("userAgent", session.getUserAgent());
        sessionMap.put("deviceType", session.getDeviceType());
        sessionMap.put("createdAt", session.getCreatedAt());
        sessionMap.put("lastActivityAt", session.getLastActivityAt());
        sessionMap.put("expiryTime", session.getExpiryTime());
        return sessionMap;
    }
}
