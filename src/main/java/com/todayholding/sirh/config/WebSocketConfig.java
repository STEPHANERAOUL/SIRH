package com.todayholding.sirh.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration WebSocket pour les notifications en temps réel.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configure le broker de messages.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Activer le broker simple pour les messages aux clients
        config.enableSimpleBroker("/topic");

        // Préfixe pour les messages envoyés aux contrôleurs @MessageMapping
        config.setApplicationDestinationPrefixes("/app");

        // Configuration des limites de taille des messages (via les propriétés du broker)
        // Ces méthodes n'existent pas directement dans MessageBrokerRegistry,
        // mais peuvent être configurées via des propriétés système ou un SimpleBrokerMessageHandler
    }

    /**
     * Configure les endpoints WebSocket.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint pour la connexion WebSocket
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();

        // Endpoint pour les notifications
        registry.addEndpoint("/ws/notifications")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}