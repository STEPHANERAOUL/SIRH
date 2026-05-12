package com.todayholding.sirh.service;

import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class WebSocketSessionService {

    @Autowired
    private UserRepository userRepository;

    // Stockage des sessions WebSocket (sessionId -> userId, connectTime)
    private final Map<String, Map<String, Object>> webSocketSessions = new ConcurrentHashMap<>();

    // Stockage des sessions par utilisateur (userId -> List<sessionId>)
    private final Map<Long, List<String>> sessionsByUser = new ConcurrentHashMap<>();

    /**
     * Enregistre une nouvelle session WebSocket.
     */
    public void registerSession(Long userId, String sessionId) {
        // Enregistrer la session
        Map<String, Object> sessionInfo = new HashMap<>();
        sessionInfo.put("userId", userId);
        sessionInfo.put("connectTime", LocalDateTime.now());
        sessionInfo.put("lastActivity", LocalDateTime.now());
        webSocketSessions.put(sessionId, sessionInfo);

        // Ajouter à la liste des sessions de l'utilisateur
        sessionsByUser.computeIfAbsent(userId, k -> new ArrayList<>()).add(sessionId);
    }

    /**
     * Désenregistre une session WebSocket.
     */
    public void unregisterSession(Long userId, String sessionId) {
        // Supprimer de la liste des sessions
        webSocketSessions.remove(sessionId);

        // Supprimer de la liste des sessions de l'utilisateur
        List<String> sessionIds = sessionsByUser.get(userId);
        if (sessionIds != null) {
            sessionIds.remove(sessionId);
            if (sessionIds.isEmpty()) {
                sessionsByUser.remove(userId);
            }
        }
    }

    /**
     * Met à jour l'activité d'une session WebSocket.
     */
    public void updateSessionActivity(String sessionId) {
        Map<String, Object> sessionInfo = webSocketSessions.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.put("lastActivity", LocalDateTime.now());
        }
    }

    /**
     * Récupère l'ID de l'utilisateur associé à une session.
     */
    public Long getUserIdBySessionId(String sessionId) {
        Map<String, Object> sessionInfo = webSocketSessions.get(sessionId);
        if (sessionInfo != null) {
            return (Long) sessionInfo.get("userId");
        }
        return null;
    }

    /**
     * Récupère les sessions d'un utilisateur.
     */
    public List<Map<String, Object>> getSessionsByUser(Long userId) {
        List<String> sessionIds = sessionsByUser.get(userId);
        if (sessionIds == null) {
            return Collections.emptyList();
        }

        return sessionIds.stream()
                .map(webSocketSessions::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les sessions actives.
     */
    public List<Map<String, Object>> getAllActiveSessions() {
        return webSocketSessions.values().stream()
                .collect(Collectors.toList());
    }

    /**
     * Récupère le nombre de sessions actives.
     */
    public long getActiveSessionCount() {
        return webSocketSessions.size();
    }

    /**
     * Récupère les statistiques des sessions WebSocket.
     */
    public Map<String, Object> getSessionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", webSocketSessions.size());
        stats.put("usersWithSessions", sessionsByUser.size());

        // Statistiques par utilisateur
        Map<String, Object> userStats = new HashMap<>();
        sessionsByUser.forEach((userId, sessionIds) -> {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                userStats.put(user.getUsername(), sessionIds.size());
            }
        });
        stats.put("sessionsByUser", userStats);

        return stats;
    }

    /**
     * Déconnecte une session WebSocket.
     */
    public void disconnectSession(String sessionId, String username) {
        Long userId = getUserIdBySessionId(sessionId);
        if (userId != null) {
            unregisterSession(userId, sessionId);
        }
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur sauf une.
     */
    public void disconnectOtherSessions(Long userId, String currentSessionId) {
        List<String> sessionIds = sessionsByUser.get(userId);
        if (sessionIds != null) {
            sessionIds.stream()
                    .filter(sessionId -> !sessionId.equals(currentSessionId))
                    .forEach(sessionId -> unregisterSession(userId, sessionId));
        }
    }

    /**
     * Déconnecte toutes les sessions d'un utilisateur.
     */
    public void disconnectAllSessions(Long userId) {
        List<String> sessionIds = sessionsByUser.get(userId);
        if (sessionIds != null) {
            sessionIds.forEach(sessionId -> unregisterSession(userId, sessionId));
        }
    }

    /**
     * Envoie un message de test à une session.
     */
    public void sendTestMessageToSession(String sessionId, String message) {
        // Utiliser WebSocketService pour envoyer le message
        // (Injection circulaire évitée via ApplicationContext ou Event)
        // Pour simplifier, on utilise un événement ou on injecte WebSocketService ici
    }
}