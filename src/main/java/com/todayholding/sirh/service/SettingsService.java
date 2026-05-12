package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.SettingsRequest;
import com.todayholding.sirh.dto.response.SettingsResponse;
import com.todayholding.sirh.model.Settings;
import com.todayholding.sirh.repository.SettingsRepository;
import com.todayholding.sirh.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SettingsService {

    @Autowired
    private SettingsRepository settingsRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Crée un nouveau paramètre.
     */
    @Transactional
    public SettingsResponse createSetting(SettingsRequest settingsRequest) {
        Settings setting = Settings.builder()
                .key(settingsRequest.getKey())
                .value(settingsRequest.getValue())
                .description(settingsRequest.getDescription())
                .category(settingsRequest.getCategory())
                .dataType(settingsRequest.getDataType())
                .isEditable(settingsRequest.isEditable())
                .isVisible(settingsRequest.isVisible())
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        Settings savedSetting = settingsRepository.save(setting);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_SETTING",
                "Settings",
                savedSetting.getId(),
                null,
                "Paramètre créé: " + savedSetting.getKey(),
                null
        );

        return mapToSettingsResponse(savedSetting);
    }

    /**
     * Récupère tous les paramètres avec pagination.
     */
    public Page<SettingsResponse> getAllSettings(String category, Pageable pageable) {
        Page<Settings> settings;
        if (category != null) {
            settings = settingsRepository.findByCategory(category, pageable);
        } else {
            settings = settingsRepository.findAll(pageable);
        }
        return settings.map(this::mapToSettingsResponse);
    }

    /**
     * Récupère un paramètre par sa clé.
     */
    public Optional<SettingsResponse> getSettingByKey(String key) {
        return settingsRepository.findByKey(key)
                .map(this::mapToSettingsResponse);
    }

    /**
     * Récupère un paramètre par son ID.
     */
    public Optional<SettingsResponse> getSettingById(Long id) {
        return settingsRepository.findById(id)
                .map(this::mapToSettingsResponse);
    }

    /**
     * Met à jour un paramètre.
     */
    @Transactional
    public SettingsResponse updateSetting(Long id, SettingsRequest settingsRequest) {
        Settings setting = settingsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paramètre non trouvé"));

        setting.setValue(settingsRequest.getValue());
        setting.setDescription(settingsRequest.getDescription());
        setting.setCategory(settingsRequest.getCategory());
        setting.setDataType(settingsRequest.getDataType());
        setting.setIsEditable(settingsRequest.isEditable());
        setting.setIsVisible(settingsRequest.isVisible());
        setting.setUpdatedAt(LocalDateTime.now());
        setting.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Settings updatedSetting = settingsRepository.save(setting);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_SETTING",
                "Settings",
                updatedSetting.getId(),
                null,
                "Paramètre mis à jour: " + updatedSetting.getKey(),
                null
        );

        return mapToSettingsResponse(updatedSetting);
    }

    /**
     * Supprime un paramètre.
     */
    @Transactional
    public void deleteSetting(Long id) {
        Settings setting = settingsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paramètre non trouvé"));

        settingsRepository.delete(setting);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_SETTING",
                "Settings",
                id,
                null,
                "Paramètre supprimé: " + setting.getKey(),
                null
        );
    }

    /**
     * Récupère les paramètres par catégorie.
     */
    public List<SettingsResponse> getSettingsByCategory(String category) {
        return settingsRepository.findByCategory(category).stream()
                .map(this::mapToSettingsResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les paramètres modifiables.
     */
    public List<SettingsResponse> getEditableSettings() {
        return settingsRepository.findByIsEditableTrue().stream()
                .map(this::mapToSettingsResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les catégories de paramètres.
     */
    public List<String> getSettingCategories() {
        return settingsRepository.findDistinctCategories();
    }

    /**
     * Recherche des paramètres.
     */
    public Page<SettingsResponse> searchSettings(String query, Pageable pageable) {
        return settingsRepository.searchByKeyOrDescription(query, pageable)
                .map(this::mapToSettingsResponse);
    }

    /**
     * Récupère la valeur d'un paramètre.
     */
    public String getSettingValue(String key) {
        return settingsRepository.findByKey(key)
                .map(Settings::getValue)
                .orElseThrow(() -> new RuntimeException("Paramètre non trouvé: " + key));
    }

    /**
     * Récupère la valeur d'un paramètre avec une valeur par défaut.
     */
    public String getSettingValue(String key, String defaultValue) {
        return settingsRepository.findByKey(key)
                .map(Settings::getValue)
                .orElse(defaultValue);
    }

    /**
     * Récupère un paramètre comme un entier.
     */
    public int getSettingValueAsInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getSettingValue(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Récupère un paramètre comme un booléen.
     */
    public boolean getSettingValueAsBoolean(String key, boolean defaultValue) {
        try {
            return Boolean.parseBoolean(getSettingValue(key, String.valueOf(defaultValue)));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Récupère un paramètre comme un double.
     */
    public double getSettingValueAsDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(getSettingValue(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Convertit une entité Settings en SettingsResponse.
     */
    private SettingsResponse mapToSettingsResponse(Settings setting) {
        return SettingsResponse.builder()
                .id(setting.getId())
                .key(setting.getKey())
                .value(setting.getValue())
                .description(setting.getDescription())
                .category(setting.getCategory())
                .dataType(setting.getDataType())
                .isEditable(setting.isEditable())
                .isVisible(setting.isVisible())
                .createdAt(setting.getCreatedAt())
                .createdBy(setting.getCreatedBy())
                .updatedAt(setting.getUpdatedAt())
                .updatedBy(setting.getUpdatedBy())
                .build();
    }
}