package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des permissions.
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByName(String name);

    List<Permission> findByCategory(String category);

    List<Permission> findByResource(String resource);

    List<Permission> findByAction(String action);

    @Query("SELECT p FROM Permission p WHERE p.name LIKE %:query%")
    List<Permission> searchPermissions(@Param("query") String query);

    @Query("SELECT p FROM Permission p WHERE p.category = :category AND p.resource = :resource AND p.action = :action")
    Optional<Permission> findByCategoryAndResourceAndAction(
            @Param("category") String category,
            @Param("resource") String resource,
            @Param("action") String action);

    @Query("SELECT p FROM Permission p WHERE p.category IN :categories")
    List<Permission> findByCategories(@Param("categories") List<String> categories);
}
