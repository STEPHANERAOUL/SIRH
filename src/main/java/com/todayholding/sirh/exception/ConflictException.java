package com.todayholding.sirh.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception pour les conflits de ressources.
 * Utilisée lorsque deux ressources ont le même identifiant unique (ex: matricule, email, etc.).
 */
public class ConflictException extends SIRHException {

    /**
     * Constructeur avec un message d'erreur.
     * @param message Message d'erreur.
     */
    public ConflictException(String message) {
        super(message, "CONFLICT", HttpStatus.CONFLICT);
    }

    /**
     * Constructeur avec un message d'erreur et une cause.
     * @param message Message d'erreur.
     * @param cause Cause de l'erreur.
     */
    public ConflictException(String message, Throwable cause) {
        super(message, cause, "CONFLICT", HttpStatus.CONFLICT);
    }

    /**
     * Constructeur avec un message d'erreur et des données supplémentaires.
     * @param message Message d'erreur.
     * @param data Données supplémentaires (ex: {"field": "email", "value": "test@example.com"}).
     */
    public ConflictException(String message, Object data) {
        super(message, null, "CONFLICT", HttpStatus.CONFLICT, data);
    }
}
