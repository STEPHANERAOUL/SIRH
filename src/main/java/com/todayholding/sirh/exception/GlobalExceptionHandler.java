package com.todayholding.sirh.exception;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.ErrorResponse;
import com.todayholding.sirh.exception.*;
import com.todayholding.sirh.security.SecurityAuditLogger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

import javax.naming.LimitExceededException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des exceptions pour l'API.
 * Centralise la gestion des erreurs et retourne des réponses JSON structurées.
 */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final SecurityAuditLogger securityAuditLogger;

    public GlobalExceptionHandler(SecurityAuditLogger securityAuditLogger) {
        this.securityAuditLogger = securityAuditLogger;
    }

    /**
     * Gère les exceptions de validation (ex: @Valid).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fieldError -> fieldError.getField(),
                        fieldError -> fieldError.getDefaultMessage()
                ));

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("VALIDATION_ERROR")
                .message("Erreurs de validation")
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .validationErrors(errors.values().stream().toList())
                .details(Map.of("fields", errors))
                .build();

        return ResponseEntity.badRequest().body(ApiResponse.error(
                "Erreurs de validation",
                "VALIDATION_ERROR",
                Map.of("errors", errors)
        ));
    }

    /**
     * Gère les exceptions d'authentification.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        String errorCode = "AUTHENTICATION_FAILED";
        String message = "Échec de l'authentification";

        if (ex instanceof BadCredentialsException) {
            message = "Identifiants invalides";
            errorCode = "INVALID_CREDENTIALS";
        } else if (ex instanceof DisabledException) {
            message = "Compte désactivé";
            errorCode = "ACCOUNT_DISABLED";
        } else if (ex instanceof LockedException) {
            message = "Compte verrouillé";
            errorCode = "ACCOUNT_LOCKED";
        }

        // Journaliser l'événement
        String username = ((HttpServletRequest) request).getParameter("username");
        if (username == null) {
            username = "UNKNOWN";
        }
        securityAuditLogger.logLoginAttempt(username, false, ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }

    /**
     * Gère les exceptions d'accès refusé.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        String errorCode = "ACCESS_DENIED";
        String message = "Accès refusé: Vous n'avez pas les permissions nécessaires";

        // Journaliser l'événement
        String username = SecurityContextHolder.getContext().getAuthentication() != null ?
                SecurityContextHolder.getContext().getAuthentication().getName() : "ANONYMOUS";
        String path = ((HttpServletRequest) request).getRequestURI();
        String method = ((HttpServletRequest) request).getMethod();
        securityAuditLogger.logAccessDenied(username, path, method);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }

    /**
     * Gère les exceptions de ressource non trouvée.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        String errorCode = "RESOURCE_NOT_FOUND";
        String message = ex.getMessage();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .details(Map.of(
                        "resource", ex.getResourceName(),
                        "field", ex.getFieldName(),
                        "value", ex.getFieldValue()
                ))
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode, errorResponse.getDetails()));
    }

    /**
     * Gère les exceptions SIRH personnalisées.
     */
    @ExceptionHandler(SIRHException.class)
    public ResponseEntity<ApiResponse<?>> handleSIRHException(SIRHException ex, WebRequest request) {
        HttpStatus status = ex.getStatus()!= null ? ex.getStatus() : HttpStatus.BAD_REQUEST;
        String errorCode = ex.getErrorCode() != null ? ex.getErrorCode() : "SIRH_ERROR";
        String message = ex.getMessage();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }

    /**
     * Gère les exceptions de conflit (ex: doublon).
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<?>> handleConflictException(ConflictException ex, WebRequest request) {
        HttpStatus status = HttpStatus.CONFLICT;
        String errorCode = "CONFLICT";
        String message = ex.getMessage();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }

    /**
     * Gère les exceptions de limite dépassée.
     */
    @ExceptionHandler(LimitExceededException.class)
    public ResponseEntity<ApiResponse<?>> handleLimitExceededException(LimitExceededException ex, WebRequest request) {
        HttpStatus status = HttpStatus.TOO_MANY_REQUESTS;
        String errorCode = "LIMIT_EXCEEDED";
        String message = ex.getMessage();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }

    /**
     * Gère toutes les autres exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleAllExceptions(Exception ex, WebRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String errorCode = "INTERNAL_SERVER_ERROR";
        String message = "Une erreur interne est survenue";

        // En développement, on peut afficher plus de détails
        if (System.getProperty("spring.profiles.active", "").contains("dev")) {
            message = ex.getMessage() != null ? ex.getMessage() : "Erreur interne";
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(((HttpServletRequest) request).getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(ApiResponse.error(message, errorCode));
    }
}