package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.NotificationResponse;
import com.todayholding.sirh.service.NotificationService;
import com.todayholding.sirh.service.WebSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
public class WebSocketController {

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Endpoint pour s'abonner aux notifications de l'utilisateur connecté.
     * Les clients doivent s'abonner à /user/queue/notifications pour recevoir leurs notifications.
     */
    @SubscribeMapping("/user/queue/notifications")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public List<NotificationResponse> subscribeToUserNotifications(SimpMessageHeaderAccessor headerAccessor) {
        String username = headerAccessor.getUser().getName();
        return notificationService.getUnreadNotificationsByUser(username);
    }

    /**
     * Endpoint pour envoyer une notification à un utilisateur spécifique.
     * Utilisé par le serveur pour pousser les notifications aux clients.
     */
    @MessageMapping("/send/notification")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public void sendNotificationToUser(
            @Payload NotificationResponse notification,
            SimpMessageHeaderAccessor headerAccessor) {
        webSocketService.sendNotificationToUser(notification.getUserId(), notification);
    }

    /**
     * Endpoint pour envoyer une notification à tous les utilisateurs.
     */
    @MessageMapping("/send/notification/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void sendNotificationToAll(
            @Payload NotificationResponse notification) {
        webSocketService.sendNotificationToAll(notification);
    }

    /**
     * Endpoint pour envoyer une notification à un groupe d'utilisateurs (ex: un département).
     */
    @MessageMapping("/send/notification/group")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public void sendNotificationToGroup(
            @Payload Map<String, Object> payload) {
        Long groupId = (Long) payload.get("groupId");
        NotificationResponse notification = (NotificationResponse) payload.get("notification");
        webSocketService.sendNotificationToGroup(groupId, notification);
    }

    /**
     * Endpoint pour marquer une notification comme lue via WebSocket.
     */
    @MessageMapping("/mark/notification/read")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public void markNotificationAsRead(
            @Payload Long notificationId,
            SimpMessageHeaderAccessor headerAccessor) {
        String username = headerAccessor.getUser().getName();
        notificationService.markNotificationAsRead(notificationId, username);
    }

    /**
     * Endpoint pour recevoir les notifications en temps réel pour un utilisateur.
     * Les clients doivent s'abonner à /topic/user/{userId}/notifications.
     */
    @SubscribeMapping("/topic/user/{userId}/notifications")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public List<NotificationResponse> subscribeToUserNotifications(
            @Payload Long userId,
            SimpMessageHeaderAccessor headerAccessor) {
        // Vérifier que l'utilisateur connecté a le droit de recevoir les notifications pour userId
        String currentUsername = headerAccessor.getUser().getName();
        if (!currentUsername.equals(notificationService.getUserById(userId).getUsername())) {
            throw new SecurityException("Accès non autorisé aux notifications de cet utilisateur");
        }
        return notificationService.getUnreadNotificationsByUser(currentUsername);
    }

    /**
     * Endpoint pour envoyer un message de test via WebSocket.
     * Utilisé pour vérifier la connectivité WebSocket.
     */
    @MessageMapping("/test/echo")
    public void testWebSocketConnection(@Payload String message, SimpMessageHeaderAccessor headerAccessor) {
        String username = headerAccessor.getUser().getName();
        webSocketService.sendTestMessageToUser(username, "Message reçu: " + message);
    }

    /**
     * Endpoint pour diffuser un message à tous les utilisateurs connectés.
     */
    @MessageMapping("/broadcast")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @SendTo("/topic/public")
    public String broadcastMessage(@Payload String message) {
        return "Message diffusé à tous: " + message;
    }
}
