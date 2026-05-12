package com.todayholding.sirh.security;

import com.todayholding.sirh.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/**
 * Utilitaires pour la sécurité.
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Classe utilitaire
    }

    /**
     * Récupère l'utilisateur connecté.
     */
    public static Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return Optional.of(((CustomUserDetails) principal).getUser());
        } else if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            // En production, charger l'utilisateur depuis la base de données
            return Optional.empty();
        }

        return Optional.empty();
    }

    /**
     * Récupère le nom d'utilisateur de l'utilisateur connecté.
     */
    public static Optional<String> getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return Optional.of(((UserDetails) principal).getUsername());
        } else if (principal instanceof String) {
            return Optional.of((String) principal);
        }

        return Optional.empty();
    }

    /**
     * Récupère l'ID de l'utilisateur connecté.
     */
    public static Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(User::getId);
    }

    /**
     * Vérifie si l'utilisateur connecté a un rôle spécifique.
     */
    public static boolean hasRole(String roleName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + roleName));
    }

    /**
     * Vérifie si l'utilisateur connecté a une permission spécifique.
     */
    public static boolean hasPermission(String permissionName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(permissionName));
    }

    /**
     * Vérifie si l'utilisateur connecté a une permission par catégorie/ressource/action.
     */
    public static boolean hasPermission(String category, String resource, String action) {
        return hasPermission(category + "_" + action);
    }

    /**
     * Vérifie si l'utilisateur connecté est un super administrateur.
     */
    public static boolean isSuperAdmin() {
        return hasRole("SUPER_ADMIN");
    }

    /**
     * Vérifie si l'utilisateur connecté est un administrateur.
     */
    public static boolean isAdmin() {
        return hasRole("SUPER_ADMIN") || hasRole("ADMIN_GENERAL") || hasRole("ADMIN");
    }

    /**
     * Vérifie si l'utilisateur connecté est un DRH ou RH.
     */
    public static boolean isHR() {
        return hasRole("SUPER_ADMIN") || hasRole("ADMIN_GENERAL") || hasRole("DRH") || hasRole("RH");
    }

    /**
     * Vérifie si l'utilisateur connecté est un manager.
     */
    public static boolean isManager() {
        return hasRole("SUPER_ADMIN") || hasRole("ADMIN_GENERAL") || hasRole("DRH") ||
                hasRole("RH") || hasRole("PERSONNEL_MANAGER");
    }

    public static String getClientIP() {
        return null;
    }

    public static String getUserAgent() {
        return null;
    }
}
