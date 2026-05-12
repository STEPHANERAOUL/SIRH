package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.PushNotificationRequest;
import com.todayholding.sirh.model.DeviceToken;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.DeviceTokenRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PushNotificationService {

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${firebase.api-key:}")
    private String firebaseApiKey;

    @Value("${firebase.url:https://fcm.googleapis.com/fcm/send}")
    private String firebaseUrl;

    /**
     * Envoie une notification push à un utilisateur.
     */
    public Map<String, Object> sendPushNotificationToUser(PushNotificationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<DeviceToken> deviceTokens = deviceTokenRepository.findByUserId(user.getId());

        if (deviceTokens.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "Aucun token de device trouvé pour l'utilisateur " + user.getUsername(),
                    "timestamp", LocalDateTime.now()
            );
        }

        List<String> tokens = deviceTokens.stream()
                .map(DeviceToken::getToken)
                .collect(Collectors.toList());

        return sendPushNotification(tokens, request);
    }

    /**
     * Envoie une notification push à un groupe d'utilisateurs.
     */
    public Map<String, Object> sendPushNotificationToGroup(PushNotificationRequest request) {
        // Récupérer les utilisateurs du groupe (ex: département)
        List<User> users = userRepository.findByDepartmentId(request.getGroupId());

        List<String> tokens = users.stream()
                .flatMap(user -> deviceTokenRepository.findByUserId(user.getId()).stream())
                .map(DeviceToken::getToken)
                .collect(Collectors.toList());

        if (tokens.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "Aucun token de device trouvé pour le groupe " + request.getGroupId(),
                    "timestamp", LocalDateTime.now()
            );
        }

        return sendPushNotification(tokens, request);
    }

    /**
     * Envoie une notification push à tous les utilisateurs.
     */
    public Map<String, Object> sendPushNotificationToAll(PushNotificationRequest request) {
        List<DeviceToken> deviceTokens = deviceTokenRepository.findAll();

        if (deviceTokens.isEmpty()) {
            return Map.of(
                    "success", false,
                    "message", "Aucun token de device trouvé",
                    "timestamp", LocalDateTime.now()
            );
        }

        List<String> tokens = deviceTokens.stream()
                .map(DeviceToken::getToken)
                .collect(Collectors.toList());

        return sendPushNotification(tokens, request);
    }

    /**
     * Envoie une notification push à une liste de tokens.
     */
    private Map<String, Object> sendPushNotification(List<String> tokens, PushNotificationRequest request) {
        try {
            // Construire la requête pour Firebase Cloud Messaging (FCM)
            Map<String, Object> notification = new HashMap<>();
            notification.put("title", request.getTitle());
            notification.put("body", request.getBody() != null ? request.getBody() : request.getMessage());
            if (request.getImageUrl() != null) {
                notification.put("image", request.getImageUrl());
            }

            Map<String, Object> message = new HashMap<>();
            message.put("notification", notification);
            if (request.getData() != null) {
                message.put("data", request.getData());
            }
            if (request.getClickAction() != null) {
                message.put("click_action", request.getClickAction());
            }

            Map<String, Object> fcmMessage = new HashMap<>();
            if (tokens.size() == 1) {
                fcmMessage.put("to", tokens.get(0));
            } else {
                fcmMessage.put("registration_ids", tokens);
            }
            fcmMessage.putAll(message);

            // Construire les en-têtes
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "key=" + firebaseApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(fcmMessage, headers);

            // Envoyer la requête à FCM
            ResponseEntity<Map> response = restTemplate.exchange(
                    firebaseUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            // Retourner le résultat
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("tokens", tokens.size());
            result.put("response", response.getBody());
            result.put("timestamp", LocalDateTime.now());

            return result;

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "error", e.getMessage(),
                    "timestamp", LocalDateTime.now()
            );
        }
    }

    /**
     * Enregistre un token de device pour un utilisateur.
     */
    public Map<String, Object> registerDeviceToken(String username, String token, String platform, String type) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifier si le token existe déjà
        Optional<DeviceToken> existingToken = deviceTokenRepository.findByToken(token);
        if (existingToken.isPresent()) {
            DeviceToken deviceToken = existingToken.get();
            if (!deviceToken.getUserId().equals(user.getId())) {
                throw new RuntimeException("Ce token est déjà associé à un autre utilisateur");
            }
            // Mettre à jour le token existant
            deviceToken.setPlatform(platform);
            deviceToken.setType(type);
            deviceToken.setUpdatedAt(LocalDateTime.now());
            deviceTokenRepository.save(deviceToken);
            return Map.of(
                    "success", true,
                    "message", "Token de device mis à jour avec succès",
                    "token", deviceToken
            );
        }

        // Créer un nouveau token
        DeviceToken deviceToken = DeviceToken.builder()
                .userId(user.getId())
                .token(token)
                .platform(platform)
                .type(type)
                .createdAt(LocalDateTime.now())
                .build();

        deviceTokenRepository.save(deviceToken);

        return Map.of(
                "success", true,
                "message", "Token de device enregistré avec succès",
                "token", deviceToken
        );
    }

    /**
     * Désenregistre un token de device.
     */
    public void unregisterDeviceToken(String username, String token) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        DeviceToken deviceToken = deviceTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token de device non trouvé"));

        if (!deviceToken.getUserId().equals(user.getId())) {
            throw new RuntimeException("Ce token n'est pas associé à cet utilisateur");
        }

        deviceTokenRepository.delete(deviceToken);
    }

    /**
     * Récupère les tokens de device d'un utilisateur.
     */
    public List<Map<String, Object>> getUserDeviceTokens(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return deviceTokenRepository.findByUserId(user.getId()).stream()
                .map(token -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", token.getId());
                    map.put("token", token.getToken());
                    map.put("platform", token.getPlatform());
                    map.put("type", token.getType());
                    map.put("createdAt", token.getCreatedAt());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère les statistiques des notifications push.
     */
    public Map<String, Object> getPushNotificationStats(String period) {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques globales
        long totalTokens = deviceTokenRepository.count();
        long totalUsersWithTokens = deviceTokenRepository.countDistinctByUserId();

        stats.put("totalTokens", totalTokens);
        stats.put("totalUsersWithTokens", totalUsersWithTokens);

        // Statistiques par plateforme
        Map<String, Long> tokensByPlatform = (Map<String, Long>) deviceTokenRepository.countByPlatform();
        stats.put("tokensByPlatform", tokensByPlatform);

        // Statistiques par type
        Map<String, Long> tokensByType = (Map<String, Long>) deviceTokenRepository.countByType();
        stats.put("tokensByType", tokensByType);

        return stats;
    }

    /**
     * Envoie une notification push de test.
     */
    public Map<String, Object> testPushNotification(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        PushNotificationRequest request = new PushNotificationRequest();
        request.setUserId(user.getId());
        request.setTitle("Test de Notification Push");
        request.setMessage("Ceci est un message de test pour vérifier que les notifications push fonctionnent.");
        request.setBody("Si vous voyez cette notification, votre appareil est correctement configuré pour recevoir des notifications push.");
        request.setData(Map.of(
                "type", "TEST",
                "timestamp", LocalDateTime.now().toString()
        ));

        return sendPushNotificationToUser(request);
    }

    /**
     * Récupère le nom d'utilisateur par ID.
     */
    public String getUsernameById(Long userId) {
        return userRepository.findById(userId)
                .map(User::getUsername)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
}