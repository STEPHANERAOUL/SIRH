package com.todayholding.sirh.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception pour les ressources non trouvées.
 * Utilisée lorsque qu'une ressource (ex: utilisateur, employé, contrat) n'est pas trouvée
 * en base de données.
 */
@Getter
public class ResourceNotFoundException extends SIRHException {

    private final String resourceName; // Nom de la ressource (ex: "User", "Employee")
    private final String fieldName;    // Nom du champ utilisé pour la recherche (ex: "id", "email", "matricule")
    private final Object fieldValue;   // Valeur du champ (ex: 1L, "test@example.com", "EMP123")

    /**
     * Constructeur avec le nom de la ressource, le nom du champ et la valeur du champ.
     * @param resourceName Nom de la ressource (ex: "User").
     * @param fieldName Nom du champ (ex: "id").
     * @param fieldValue Valeur du champ (ex: 1L).
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(
                String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue),
                "RESOURCE_NOT_FOUND",
                HttpStatus.NOT_FOUND
        );
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructeur avec le nom de la ressource, le nom du champ, la valeur du champ et une cause.
     * @param resourceName Nom de la ressource.
     * @param fieldName Nom du champ.
     * @param fieldValue Valeur du champ.
     * @param cause Cause de l'erreur.
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue, Throwable cause) {
        super(
                String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue),
                cause,
                "RESOURCE_NOT_FOUND",
                HttpStatus.NOT_FOUND
        );
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructeur avec le nom de la ressource, le nom du champ, la valeur du champ et des données supplémentaires.
     * @param resourceName Nom de la ressource.
     * @param fieldName Nom du champ.
     * @param fieldValue Valeur du champ.
     * @param data Données supplémentaires.
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue, Object data) {
        super(
                String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue),
                null,
                "RESOURCE_NOT_FOUND",
                HttpStatus.NOT_FOUND,
                data
        );
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
}