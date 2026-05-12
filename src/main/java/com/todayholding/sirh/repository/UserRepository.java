package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Role;
import com.todayholding.sirh.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Trouver un utilisateur par nom d'utilisateur
    Optional<User> findByUsername(String username);
    // Cette syntaxe peut ne pas fonctionner avec toutes les versions de Spring Data
    List<User> findByRoles_NameIn(Collection<String> roleNames);
    // Trouver les utilisateurs ayant un rôle dans une liste de noms de rôles
    List<User> findByRoles_NameIn(List<String> roleNames);

    // Alternative : Utiliser @Query pour plus de contrôle
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name IN :roleNames")
    List<User> findByRoleNames(@Param("roleNames") Collection<String> roleNames);

    // Trouver un utilisateur par email
    Optional<User> findByEmail(String email);

    // Trouver un utilisateur par nom d'utilisateur ou email
    Optional<User> findByUsernameOrEmail(String username, String email);

    // Trouver les utilisateurs par rôle
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    // Trouver les utilisateurs actifs
    List<User> findByIsActiveTrue();

    // Trouver les utilisateurs désactivés
    List<User> findByIsActiveFalse();

    // Trouver les utilisateurs par statut 2FA
    List<User> findByIs2faEnabled(boolean is2faEnabled);

    // Trouver les utilisateurs par département (via l'employé associé)
    @Query("SELECT u FROM User u JOIN u.employee e WHERE e.department.id = :departmentId")
    List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    // Trouver les utilisateurs par poste (via l'employé associé)
    @Query("SELECT u FROM User u JOIN u.employee e WHERE e.position = :position")
    List<User> findByPosition(@Param("position") String position);

    // Trouver les utilisateurs par statut
    List<User> findByStatus(String status);

    // Trouver les utilisateurs verrouillés
    List<User> findByIsAccountLockedTrue();

    // Trouver les utilisateurs non verrouillés
    List<User> findByIsAccountLockedFalse();

    // Trouver les utilisateurs par date de création
    List<User> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les utilisateurs avec pagination
    Page<User> findByIsActiveTrue(Pageable pageable);

    // Trouver les utilisateurs par nom ou email
    @Query("SELECT u FROM User u WHERE u.username LIKE %:query% OR u.email LIKE %:query% OR u.firstName LIKE %:query% OR u.lastName LIKE %:query%")
    Page<User> searchUsers(@Param("query") String query, Pageable pageable);

    // Vérifier si un nom d'utilisateur existe
    boolean existsByUsername(String username);

    // Vérifier si un email existe
    boolean existsByEmail(String email);

    // Compter les utilisateurs par rôle
    @Query("SELECT r.name, COUNT(u) as count FROM User u JOIN u.roles r GROUP BY r.name")
    List<Object[]> countUsersByRole();

    // Compter les utilisateurs actifs/inactifs
    @Query("SELECT u.isActive, COUNT(u) as count FROM User u GROUP BY u.isActive")
    List<Object[]> countUsersByStatus();

    // Trouver les utilisateurs avec 2FA activé
    @Query("SELECT u FROM User u WHERE u.is2faEnabled = true")
    List<User> findUsersWith2FAEnabled();

    Optional<Role> findRoleByName(String roleName);

    long countByIsActiveTrue();
}