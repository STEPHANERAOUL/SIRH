package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.response.NotificationResponse;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebSocketSessionService webSocketSessionService;

    // Stockage des sessions actives (userId -> sessionIds)
    private final Map<Long, Set<String>> activeSessions = new ConcurrentHashMap<>();

    /**
     * Envoie une notification à un utilisateur spécifique via WebSocket.
     */
    public void sendNotificationToUser(Long userId, NotificationResponse notification) {
        Set<String> sessionIds = activeSessions.get(userId);
        if (sessionIds != null && !sessionIds.isEmpty()) {
            for (String sessionId : sessionIds) {
                messagingTemplate.convertAndSendToUser(
                        userId.toString(),
                        "/queue/notifications",
                        notification
                );
            }
        }
    }

    /**
     * Envoie une notification à un groupe d'utilisateurs via WebSocket.
     */
    public void sendNotificationToGroup(Long groupId, NotificationResponse notification) {
        // Récupérer les utilisateurs du groupe (ex: département)
        List<User> users = userRepository.findByDepartmentId(groupId);
        for (User user : users) {
            sendNotificationToUser(user.getId(), notification);
        }
    }

    /**
     * Envoie une notification à tous les utilisateurs via WebSocket.
     */
    public void sendNotificationToAll(NotificationResponse notification) {
        messagingTemplate.convertAndSend("/topic/notifications", notification);
    }

    /**
     * Envoie un message de test à un utilisateur via WebSocket.
     */
    public void sendTestMessageToUser(String username, String message) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        messagingTemplate.convertAndSendToUser(
                user.getId().toString(),
                "/queue/test",
                message
        );
    }

    /**
     * Envoie un message à une session WebSocket spécifique.
     */
    public void sendMessageToSession(String sessionId, Object message) {
        messagingTemplate.convertAndSendToUser(
                sessionId,
                "/queue/messages",
                message
        );
    }

    /**
     * Ajoute une session active pour un utilisateur.
     */
    public void addActiveSession(Long userId, String sessionId) {
        activeSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
        webSocketSessionService.registerSession(userId, sessionId);
    }

    /**
     * Supprime une session active pour un utilisateur.
     */
    public void removeActiveSession(Long userId, String sessionId) {
        Set<String> sessionIds = activeSessions.get(userId);
        if (sessionIds != null) {
            sessionIds.remove(sessionId);
            if (sessionIds.isEmpty()) {
                activeSessions.remove(userId);
            }
        }
        webSocketSessionService.unregisterSession(userId, sessionId);
    }

    /**
     * Récupère les sessions actives d'un utilisateur.
     */
    public Set<String> getActiveSessions(Long userId) {
        return activeSessions.getOrDefault(userId, Collections.emptySet());
    }

    /**
     * Récupère toutes les sessions actives.
     */
    public Map<Long, Set<String>> getAllActiveSessions() {
        return new HashMap<>(activeSessions);
    }

    /**
     * Déconnecte une session WebSocket.
     */
    public void disconnectSession(String sessionId) {
        // Trouver l'utilisateur associé à cette session
        Long userId = webSocketSessionService.getUserIdBySessionId(sessionId);
        if (userId != null) {
            removeActiveSession(userId, sessionId);
        }
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur sauf une.
     */
    public void disconnectOtherSessions(Long userId, String currentSessionId) {
        Set<String> sessionIds = activeSessions.get(userId);
        if (sessionIds != null) {
            sessionIds.stream()
                    .filter(sessionId -> !sessionId.equals(currentSessionId))
                    .forEach(sessionId -> {
                        messagingTemplate.convertAndSendToUser(
                                userId.toString(),
                                "/queue/disconnect",
                                "Déconnecté depuis une autre session"
                        );
                        removeActiveSession(userId, sessionId);
                    });
        }
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur.
     */
    public void disconnectAllSessions(Long userId) {
        Set<String> sessionIds = activeSessions.get(userId);
        if (sessionIds != null) {
            sessionIds.forEach(sessionId -> {
                messagingTemplate.convertAndSendToUser(
                        userId.toString(),
                        "/queue/disconnect",
                        "Déconnecté de toutes les sessions"
                );
            });
            activeSessions.remove(userId);
        }
    }
}
