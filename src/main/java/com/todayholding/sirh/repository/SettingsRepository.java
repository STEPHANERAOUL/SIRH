package com.todayholding.sirh.repository;

import aj.org.objectweb.asm.commons.Remapper;
import com.todayholding.sirh.model.Settings;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettingsRepository extends JpaRepository<Settings, Long> {

    // Méthodes de base
    Optional<Settings> findByKey(String key);
    List<Settings> findByCategory(String category);
    List<Settings> findByIsEditableTrue();

    // Méthodes pour les paramètres par catégorie
    @Query("SELECT s FROM Settings s WHERE s.category = :category AND s.isEditable = true")
    List<Settings> findEditableByCategory(@Param("category") String category);

    @Query("SELECT s FROM Settings s WHERE s.category = :category AND s.isEditable = false")
    List<Settings> findNonEditableByCategory(@Param("category") String category);

    // Méthodes pour les paramètres système
    @Query("SELECT s FROM Settings s WHERE s.category = 'SYSTEM'")
    List<Settings> findSystemSettings();

    @Query("SELECT s FROM Settings s WHERE s.category = 'HR'")
    List<Settings> findHrSettings();

    @Query("SELECT s FROM Settings s WHERE s.category = 'PAYROLL'")
    List<Settings> findPayrollSettings();

    @Query("SELECT s FROM Settings s WHERE s.category = 'NOTIFICATIONS'")
    List<Settings> findNotificationSettings();

    // Méthodes pour les paramètres de sécurité
    @Query("SELECT s FROM Settings s WHERE s.category = 'SECURITY'")
    List<Settings> findSecuritySettings();

    // Méthodes pour rechercher des paramètres
    @Query("SELECT s FROM Settings s WHERE s.key LIKE %:query% OR s.description LIKE %:query%")
    List<Settings> searchSettings(@Param("query") String query);

    // Méthodes pour les paramètres par type de données
    @Query("SELECT s FROM Settings s WHERE s.dataType = :dataType")
    List<Settings> findByDataType(@Param("dataType") String dataType);

    // Méthodes de gestion
    @Modifying
    @Query("UPDATE Settings s SET s.value = :value, s.updatedAt = CURRENT_TIMESTAMP WHERE s.key = :key")
    void updateValue(@Param("key") String key, @Param("value") String value);

    @Modifying
    @Query("UPDATE Settings s SET s.description = :description WHERE s.key = :key")
    void updateDescription(@Param("key") String key, @Param("description") String description);

    // Méthodes pour les paramètres sensibles
    @Query("SELECT s FROM Settings s WHERE s.key IN :keys")
    List<Settings> findByKeys(@Param("keys") List<String> keys);

    // Méthodes pour les paramètres avec valeurs spécifiques
    @Query("SELECT s FROM Settings s WHERE s.value = :value")
    List<Settings> findByValue(@Param("value") String value);

    @Query("SELECT s FROM Settings s WHERE s.value LIKE %:value%")
    List<Settings> findByValueContaining(@Param("value") String value);

    List<String> findDistinctCategories();

    Remapper searchByKeyOrDescription(String query, Pageable pageable);
}