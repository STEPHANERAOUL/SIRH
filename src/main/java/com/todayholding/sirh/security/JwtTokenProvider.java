package com.todayholding.sirh.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Fournisseur de tokens JWT pour la génération et la validation des tokens.
 */
@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${jwt.secret:TodayHoldingSIRHSecretKey2024TodayHoldingSIRHSecretKey2024}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}") // 24 heures en millisecondes
    private int jwtExpirationInMs;

    @Value("${jwt.refresh-expiration:604800000}") // 7 jours en millisecondes
    private int refreshExpirationInMs;

    /**
     * Génère un token JWT pour un utilisateur.
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return doGenerateToken(claims, userDetails.getUsername());
    }

    /**
     * Génère un token JWT avec des claims supplémentaires.
     */
    public String generateTokenWithClaims(UserDetails userDetails, Map<String, Object> additionalClaims) {
        Map<String, Object> claims = new HashMap<>(additionalClaims);
        return doGenerateToken(claims, userDetails.getUsername());
    }

    /**
     * Génère un refresh token pour un utilisateur.
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return doGenerateToken(claims, userDetails.getUsername(), refreshExpirationInMs);
    }

    /**
     * Génère un token JWT.
     */
    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return doGenerateToken(claims, subject, jwtExpirationInMs);
    }

    /**
     * Génère un token JWT avec une durée d'expiration personnalisée.
     */
    private String doGenerateToken(Map<String, Object> claims, String subject, int expiration) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Valide un token JWT.
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parseClaimsJws(authToken);
            return true;
        } catch (MalformedJwtException ex) {
            logger.error("Token JWT mal formé", ex);
        } catch (ExpiredJwtException ex) {
            logger.error("Token JWT expiré", ex);
        } catch (UnsupportedJwtException ex) {
            logger.error("Token JWT non supporté", ex);
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims string est vide", ex);
        }
        return false;
    }

    /**
     * Extrait le nom d'utilisateur d'un token JWT.
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * Extrait la date d'émission d'un token JWT.
     */
    public Date getIssuedAtDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getIssuedAt);
    }

    /**
     * Extrait la date d'expiration d'un token JWT.
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * Extrait une claim spécifique d'un token JWT.
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extrait toutes les claims d'un token JWT.
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Récupère la clé de signature.
     */
    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    /**
     * Récupère la durée d'expiration des tokens JWT.
     */
    public int getJwtExpirationInMs() {
        return jwtExpirationInMs;
    }

    /**
     * Récupère la durée d'expiration des refresh tokens.
     */
    public int getRefreshExpirationInMs() {
        return refreshExpirationInMs;
    }
}