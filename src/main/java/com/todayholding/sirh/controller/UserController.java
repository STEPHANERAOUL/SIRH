package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.SignupRequest;
import com.todayholding.sirh.dto.request.UserRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.UserResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs", description = "Endpoints pour la gestion des utilisateurs")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un nouvel utilisateur", description = "Crée un nouvel utilisateur dans le système")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody SignupRequest signupRequest,
            HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.createUser(signupRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur créé: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur créé avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de l'utilisateur: " + e.getMessage(), "USER_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les utilisateurs", description = "Récupère la liste de tous les utilisateurs avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<UserResponse> users = userService.getAllUsers(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_USERS",
                    "User",
                    null,
                    null,
                    "Liste des utilisateurs récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des utilisateurs récupérée avec succès", users));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des utilisateurs: " + e.getMessage(), "USER_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un utilisateur par ID", description = "Récupère les détails d'un utilisateur spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return userService.getUserById(id)
                    .map(user -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_USER",
                                "User",
                                user.getId(),
                                null,
                                "Utilisateur consulté: " + user.getUsername(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Utilisateur trouvé", user));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'utilisateur: " + e.getMessage(), "USER_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un utilisateur par nom d'utilisateur", description = "Récupère les détails d'un utilisateur par son nom d'utilisateur")
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByUsername(@PathVariable String username, HttpServletRequest request) {
        try {
            return userService.getUserByUsername(username)
                    .map(user -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_USER_BY_USERNAME",
                                "User",
                                user.getId(),
                                null,
                                "Utilisateur consulté: " + user.getUsername(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Utilisateur trouvé", user));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'utilisateur: " + e.getMessage(), "USER_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un utilisateur", description = "Met à jour les informations d'un utilisateur existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or #userRequest.username == authentication.name")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest userRequest,
            HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.updateUser(id, userRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur mis à jour: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur mis à jour avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de l'utilisateur: " + e.getMessage(), "USER_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un utilisateur", description = "Supprime un utilisateur du système")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            userService.deleteUser(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_USER",
                    "User",
                    id,
                    null,
                    "Utilisateur supprimé avec l'ID: " + id,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de l'utilisateur: " + e.getMessage(), "USER_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des utilisateurs", description = "Recherche des utilisateurs par nom, email, etc.")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> searchUsers(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<UserResponse> users = userService.searchUsers(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_USERS",
                    "User",
                    null,
                    null,
                    "Recherche d'utilisateurs avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", users));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche d'utilisateurs: " + e.getMessage(), "USER_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Activer un utilisateur", description = "Active un utilisateur désactivé")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<UserResponse>> activateUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.activateUser(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ACTIVATE_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur activé: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur activé avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation de l'utilisateur: " + e.getMessage(), "USER_ACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver un utilisateur", description = "Désactive un utilisateur")
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<UserResponse>> deactivateUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.deactivateUser(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DEACTIVATE_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur désactivé: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur désactivé avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la désactivation de l'utilisateur: " + e.getMessage(), "USER_DEACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Verrouiller un utilisateur", description = "Verrouille un utilisateur après trop de tentatives de connexion échouées")
    @PostMapping("/{id}/lock")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> lockUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.lockUser(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LOCK_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur verrouillé: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur verrouillé avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du verrouillage de l'utilisateur: " + e.getMessage(), "USER_LOCK_FAILED")
            );
        }
    }

    @Operation(summary = "Déverrouiller un utilisateur", description = "Déverrouille un utilisateur verrouillé")
    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> unlockUser(@PathVariable Long id, HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.unlockUser(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UNLOCK_USER",
                    "User",
                    userResponse.getId(),
                    null,
                    "Utilisateur déverrouillé: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Utilisateur déverrouillé avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du déverrouillage de l'utilisateur: " + e.getMessage(), "USER_UNLOCK_FAILED")
            );
        }
    }

    @Operation(summary = "Réinitialiser les tentatives de connexion échouées", description = "Réinitialise le compteur de tentatives de connexion échouées")
    @PostMapping("/{id}/reset-failed-attempts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<UserResponse>> resetFailedLoginAttempts(@PathVariable Long id, HttpServletRequest request) {
        try {
            UserResponse userResponse = userService.resetFailedLoginAttempts(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "RESET_FAILED_ATTEMPTS",
                    "User",
                    userResponse.getId(),
                    null,
                    "Tentatives de connexion échouées réinitialisées pour: " + userResponse.getUsername(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Tentatives de connexion réinitialisées avec succès", userResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la réinitialisation des tentatives: " + e.getMessage(), "RESET_ATTEMPTS_FAILED")
            );
        }
    }
}
