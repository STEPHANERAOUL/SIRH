package com.todayholding.sirh.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Classe de base pour toutes les exceptions personnalisées de l'application SIRH.
 * Inclut un code d'erreur, un statut HTTP et un message détaillé.
 */
@Getter
public class SIRHException extends RuntimeException {

    private final String errorCode; // Code d'erreur unique (ex: "USER_NOT_FOUND", "INVALID_INPUT")
    private final HttpStatus status; // Statut HTTP associé à l'erreur (ex: 400, 404, 500)
    private final Object data; // Données supplémentaires (optionnel)

    /**
     * Constructeur avec un message d'erreur.
     * @param message Message d'erreur.
     */
    public SIRHException(String message) {
        this(message, "GENERIC_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    /**
     * Constructeur avec un message d'erreur et une cause.
     * @param message Message d'erreur.
     * @param cause Cause de l'erreur.
     */
    public SIRHException(String message, Throwable cause) {
        this(message, cause, "GENERIC_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    /**
     * Constructeur complet avec tous les champs.
     * @param message Message d'erreur.
     * @param errorCode Code d'erreur unique.
     * @param status Statut HTTP.
     */
    public SIRHException(String message, String errorCode, HttpStatus status) {
        this(message, null, errorCode, status, null);
    }

    /**
     * Constructeur complet avec tous les champs, y compris la cause.
     * @param message Message d'erreur.
     * @param cause Cause de l'erreur.
     * @param errorCode Code d'erreur unique.
     * @param status Statut HTTP.
     */
    public SIRHException(String message, Throwable cause, String errorCode, HttpStatus status) {
        this(message, cause, errorCode, status, null);
    }

    /**
     * Constructeur complet avec tous les champs, y compris les données supplémentaires.
     * @param message Message d'erreur.
     * @param cause Cause de l'erreur.
     * @param errorCode Code d'erreur unique.
     * @param status Statut HTTP.
     * @param data Données supplémentaires.
     */
    public SIRHException(String message, Throwable cause, String errorCode, HttpStatus status, Object data) {
        super(message, cause);
        this.errorCode = errorCode;
        this.status = status;
        this.data = data;
    }

    /**
     * Récupère le statut HTTP sous forme de code numérique.
     * @return Code numérique du statut HTTP (ex: 404, 500).
     */
    public int getStatus() {
        return status.value();
    }
}