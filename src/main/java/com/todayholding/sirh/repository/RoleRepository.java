package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository pour la gestion des rôles.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    List<Role> findByNameIn(Set<String> names);

    @Query("SELECT r FROM Role r WHERE r.isActive = true")
    List<Role> findAllActive();

    @Query("SELECT r FROM Role r WHERE r.name LIKE %:query% AND r.isActive = true")
    List<Role> searchRoles(@Param("query") String query);

    @Query("SELECT r FROM Role r JOIN r.permissions p WHERE p.id = :permissionId AND r.isActive = true")
    List<Role> findByPermissionId(@Param("permissionId") Long permissionId);

    @Query("SELECT r FROM Role r WHERE r.isSystem = true")
    List<Role> findSystemRoles();

    @Query("SELECT r FROM Role r WHERE r.isSystem = false")
    List<Role> findCustomRoles();
}