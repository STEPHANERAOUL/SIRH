package com.todayholding.sirh.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todayholding.sirh.dto.response.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Point d'entrée pour gérer les erreurs d'authentification JWT.
 * Retourne une réponse JSON structurée en cas d'erreur d'authentification.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {

        // Définir le code HTTP et le type de contenu
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");

        // Créer une réponse d'erreur structurée
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .errorCode("UNAUTHORIZED")
                .message("Accès refusé: Token JWT manquant ou invalide")
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        // Écrire la réponse JSON
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
