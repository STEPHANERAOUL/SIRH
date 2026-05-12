package com.todayholding.sirh.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO pour les requêtes d'authentification via SSO (Single Sign-On).
 * Supporte les flux OAuth2 et SAML pour différents fournisseurs (Google, Microsoft, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SSORequest {

    /**
     * Fournisseur SSO (ex: GOOGLE, MICROSOFT, FACEBOOK, LINKEDIN, CUSTOM).
     */
    @NotBlank(message = "Le fournisseur SSO est requis")
    @Size(max = 50, message = "Le fournisseur SSO ne doit pas dépasser 50 caractères")
    private String provider;

    /**
     * Type de flux SSO (ex: OAUTH2, SAML, OIDC).
     */
    @NotBlank(message = "Le type de flux est requis")
    @Size(max = 20, message = "Le type de flux ne doit pas dépasser 20 caractères")
    private String flowType = "OAUTH2"; // OAUTH2, SAML, OIDC

    /**
     * Code d'autorisation (pour le flux OAuth2 "Authorization Code").
     */
    @Size(max = 500, message = "Le code d'autorisation ne doit pas dépasser 500 caractères")
    private String authorizationCode;

    /**
     * Token d'accès (pour le flux OAuth2 "Implicit" ou après échange du code).
     */
    @Size(max = 1000, message = "Le token d'accès ne doit pas dépasser 1000 caractères")
    private String accessToken;

    /**
     * ID Token (pour OpenID Connect).
     */
    @Size(max = 1000, message = "L'ID Token ne doit pas dépasser 1000 caractères")
    private String idToken;

    /**
     * Token de rafraîchissement (pour obtenir un nouveau token d'accès).
     */
    @Size(max = 1000, message = "Le token de rafraîchissement ne doit pas dépasser 1000 caractères")
    private String refreshToken;

    /**
     * URL de redirection après authentification (pour OAuth2).
     */
    @Size(max = 500, message = "L'URL de redirection ne doit pas dépasser 500 caractères")
    private String redirectUri;

    /**
     * État (state) pour la protection CSRF (pour OAuth2).
     */
    @Size(max = 100, message = "L'état ne doit pas dépasser 100 caractères")
    private String state;

    /**
     * Portée (scope) des permissions demandées (pour OAuth2).
     * Exemple: "openid email profile" pour OpenID Connect.
     */
    @Size(max = 500, message = "La portée ne doit pas dépasser 500 caractères")
    private String scope = "openid email profile";

    /**
     * Identifiant du client (Client ID) pour OAuth2.
     */
    @NotBlank(message = "L'identifiant du client est requis")
    @Size(max = 100, message = "L'identifiant du client ne doit pas dépasser 100 caractères")
    private String clientId;

    /**
     * Secret du client (Client Secret) pour OAuth2.
     */
    @Size(max = 100, message = "Le secret du client ne doit pas dépasser 100 caractères")
    private String clientSecret;

    /**
     * URL de l'endpoint d'autorisation (pour OAuth2).
     */
    @Size(max = 500, message = "L'URL de l'endpoint d'autorisation ne doit pas dépasser 500 caractères")
    private String authorizationEndpoint;

    /**
     * URL de l'endpoint de token (pour OAuth2).
     */
    @Size(max = 500, message = "L'URL de l'endpoint de token ne doit pas dépasser 500 caractères")
    private String tokenEndpoint;

    /**
     * URL de l'endpoint de déconnexion (pour OAuth2/OpenID Connect).
     */
    @Size(max = 500, message = "L'URL de l'endpoint de déconnexion ne doit pas dépasser 500 caractères")
    private String endSessionEndpoint;

    /**
     * URL de l'endpoint de découverte OpenID Connect (pour OIDC).
     */
    @Size(max = 500, message = "L'URL de découverte OpenID Connect ne doit pas dépasser 500 caractères")
    private String openidDiscoveryEndpoint;

    /**
     * URL de l'endpoint SAML (pour le flux SAML).
     */
    @Size(max = 500, message = "L'URL de l'endpoint SAML ne doit pas dépasser 500 caractères")
    private String samlEndpoint;

    /**
     * Certificat public pour la validation des signatures (pour SAML/OIDC).
     */
    @Size(max = 2000, message = "Le certificat ne doit pas dépasser 2000 caractères")
    private String publicCertificate;

    /**
     * Données supplémentaires spécifiques au fournisseur.
     * Exemple: { "realm": "example", "nonce": "abc123" } pour Keycloak.
     */
    private Map<String, String> metadata;

    /**
     * Indique si le flux SSO doit être forcé (même si l'utilisateur est déjà connecté).
     */
    private boolean forceAuth = false;

    /**
     * Langue préférée pour l'interface SSO (ex: "fr", "en").
     */
    @Size(max = 10, message = "La langue ne doit pas dépasser 10 caractères")
    private String locale;

    /**
     * Thème pour l'interface SSO (si supporté par le fournisseur).
     */
    @Size(max = 50, message = "Le thème ne doit pas dépasser 50 caractères")
    private String theme;

    /**
     * Paramètres supplémentaires pour la requête SSO.
     * Exemple: { "prompt": "consent", "login_hint": "user@example.com" }.
     */
    private Map<String, String> additionalParams;
}
