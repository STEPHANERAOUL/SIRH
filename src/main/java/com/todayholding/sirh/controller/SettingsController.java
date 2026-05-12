package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.SettingsRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.SettingsResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.SettingsService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "Paramètres", description = "Endpoints pour la gestion des paramètres système")
public class SettingsController {
    @Autowired
    private SettingsService settingsService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un paramètre", description = "Crée un nouveau paramètre système")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SettingsResponse>> createSetting(
            @Valid @RequestBody SettingsRequest settingsRequest,
            HttpServletRequest request) {
        try {
            SettingsResponse response = settingsService.createSetting(settingsRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_SETTING",
                    "Settings",
                    response.getId(),
                    null,
                    "Paramètre créé: " + response.getKey(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paramètre créé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création du paramètre: " + e.getMessage(), "SETTING_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les paramètres", description = "Récupère la liste de tous les paramètres système avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<SettingsResponse>>> getAllSettings(
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SettingsResponse> settings = settingsService.getAllSettings(category, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_SETTINGS",
                    "Settings",
                    null,
                    null,
                    "Liste des paramètres" + (category != null ? " de catégorie " + category : "") + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des paramètres récupérée avec succès", settings));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des paramètres: " + e.getMessage(), "SETTING_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un paramètre par clé", description = "Récupère un paramètre spécifique par sa clé")
    @GetMapping("/{key}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<SettingsResponse>> getSettingByKey(@PathVariable String key, HttpServletRequest request) {
        try {
            return settingsService.getSettingByKey(key)
                    .map(setting -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_SETTING",
                                "Settings",
                                setting.getId(),
                                null,
                                "Paramètre consulté: " + setting.getKey(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Paramètre trouvé", setting));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du paramètre: " + e.getMessage(), "SETTING_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un paramètre", description = "Met à jour un paramètre système existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SettingsResponse>> updateSetting(
            @PathVariable Long id,
            @Valid @RequestBody SettingsRequest settingsRequest,
            HttpServletRequest request) {
        try {
            SettingsResponse response = settingsService.updateSetting(id, settingsRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_SETTING",
                    "Settings",
                    response.getId(),
                    null,
                    "Paramètre mis à jour: " + response.getKey(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paramètre mis à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour du paramètre: " + e.getMessage(), "SETTING_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un paramètre", description = "Supprime un paramètre système")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSetting(@PathVariable Long id, HttpServletRequest request) {
        try {
            SettingsResponse setting = settingsService.getSettingById(id)
                    .orElseThrow(() -> new RuntimeException("Paramètre non trouvé"));

            settingsService.deleteSetting(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_SETTING",
                    "Settings",
                    id,
                    null,
                    "Paramètre supprimé: " + setting.getKey(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paramètre supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du paramètre: " + e.getMessage(), "SETTING_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paramètres par catégorie", description = "Récupère les paramètres pour une catégorie spécifique")
    @GetMapping("/category/{category}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<List<SettingsResponse>>> getSettingsByCategory(
            @PathVariable String category,
            HttpServletRequest request) {
        try {
            List<SettingsResponse> settings = settingsService.getSettingsByCategory(category);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SETTINGS_BY_CATEGORY",
                    "Settings",
                    null,
                    null,
                    "Liste des paramètres de catégorie " + category + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paramètres par catégorie récupérés avec succès", settings));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des paramètres par catégorie: " + e.getMessage(), "SETTINGS_BY_CATEGORY_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des paramètres", description = "Recherche des paramètres par clé ou description")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Page<SettingsResponse>>> searchSettings(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<SettingsResponse> settings = settingsService.searchSettings(query, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_SETTINGS",
                    "Settings",
                    null,
                    null,
                    "Recherche de paramètres avec la requête: " + query,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", settings));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche de paramètres: " + e.getMessage(), "SETTING_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les paramètres modifiables", description = "Récupère la liste des paramètres modifiables")
    @GetMapping("/editable")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<SettingsResponse>>> getEditableSettings(HttpServletRequest request) {
        try {
            List<SettingsResponse> settings = settingsService.getEditableSettings();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EDITABLE_SETTINGS",
                    "Settings",
                    null,
                    null,
                    "Liste des paramètres modifiables récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Paramètres modifiables récupérés avec succès", settings));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des paramètres modifiables: " + e.getMessage(), "EDITABLE_SETTINGS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer toutes les catégories de paramètres", description = "Récupère la liste de toutes les catégories de paramètres disponibles")
    @GetMapping("/categories")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<List<String>>> getSettingCategories(HttpServletRequest request) {
        try {
            List<String> categories = settingsService.getSettingCategories();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SETTING_CATEGORIES",
                    "Settings",
                    null,
                    null,
                    "Liste des catégories de paramètres récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Catégories de paramètres récupérées avec succès", categories));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des catégories de paramètres: " + e.getMessage(), "SETTING_CATEGORIES_FAILED")
            );
        }
    }
}