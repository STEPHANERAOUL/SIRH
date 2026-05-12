package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Modèle pour les rôles dans le système SIRH.
 * Permet une gestion fine des droits d'accès (RBAC) avec :
 * - Hiérarchie des rôles (héritage des permissions)
 * - Association avec les utilisateurs
 * - Association avec les permissions
 * - Audit des modifications
 */
@Entity
@Table(name = "roles",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique du rôle (ex: SUPER_ADMIN, ADMIN_GENERAL, DRH, RH, EMPLOYE)
     */
    @NotBlank(message = "Le nom du rôle est requis")
    @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères")
    @Pattern(regexp = "^[a-zA-Z_]+$", message = "Le nom ne peut contenir que des lettres et underscores")
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /**
     * Description du rôle
     */
    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    @Column(length = 255)
    private String description;

    /**
     * Indique si c'est un rôle système (ne peut pas être supprimé/modifié)
     */
    @Column(name = "is_system", nullable = false)
    @Builder.Default
    private boolean isSystem = false;

    /**
     * Niveau du rôle (pour la hiérarchie)
     */
    @Column(name = "level")
    @Builder.Default
    private int level = 0;

    /**
     * Statut du rôle (actif/inactif)
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    /**
     * Date de création
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Utilisateur qui a créé le rôle
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié le rôle en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Permissions associées à ce rôle (relation Many-to-Many)
     */
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();

    /**
     * Utilisateurs ayant ce rôle (relation Many-to-Many)
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();

    /**
     * Rôles parents (pour l'héritage des permissions)
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_hierarchy",
            joinColumns = @JoinColumn(name = "child_role_id"),
            inverseJoinColumns = @JoinColumn(name = "parent_role_id")
    )
    @Builder.Default
    private Set<Role> parentRoles = new HashSet<>();

    /**
     * Rôles enfants (pour l'héritage des permissions)
     */
    @ManyToMany(mappedBy = "parentRoles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Role> childRoles = new HashSet<>();

    /**
     * Méthode pour ajouter une permission
     */
    public void addPermission(Permission permission) {
        this.permissions.add(permission);
        permission.getRoles().add(this);
    }

    /**
     * Méthode pour supprimer une permission
     */
    public void removePermission(Permission permission) {
        this.permissions.remove(permission);
        permission.getRoles().remove(this);
    }

    /**
     * Méthode pour ajouter un rôle parent
     */
    public void addParentRole(Role parentRole) {
        this.parentRoles.add(parentRole);
        parentRole.getChildRoles().add(this);
    }

    /**
     * Méthode pour supprimer un rôle parent
     */
    public void removeParentRole(Role parentRole) {
        this.parentRoles.remove(parentRole);
        parentRole.getChildRoles().remove(this);
    }

    /**
     * Méthode pour obtenir toutes les permissions (y compris celles héritées)
     */
    public Set<Permission> getAllPermissions() {
        Set<Permission> allPermissions = new HashSet<>(this.permissions);

        for (Role parentRole : this.parentRoles) {
            allPermissions.addAll(parentRole.getAllPermissions());
        }

        return allPermissions;
    }

    /**
     * Méthode pour vérifier si le rôle a une permission spécifique
     */
    public boolean hasPermission(String permissionName) {
        return this.getAllPermissions().stream()
                .anyMatch(p -> p.getName().equals(permissionName));
    }

    /**
     * Méthode pour vérifier si le rôle a une permission par catégorie/ressource/action
     */
    public boolean hasPermission(String category, String resource, String action) {
        return this.getAllPermissions().stream()
                .anyMatch(p -> p.getCategory().equals(category) &&
                        p.getResource().equals(resource) &&
                        p.getAction().equals(action));
    }

    /**
     * Méthode pour obtenir les noms de toutes les permissions
     */
    public Set<String> getPermissionNames() {
        return this.getAllPermissions().stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());
    }

    /**
     * Méthode pour obtenir les permissions par catégorie
     */
    public Set<Permission> getPermissionsByCategory(String category) {
        return this.getAllPermissions().stream()
                .filter(p -> p.getCategory().equals(category))
                .collect(Collectors.toSet());
    }

    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", isSystem=" + isSystem +
                ", level=" + level +
                ", isActive=" + isActive +
                ", permissions=" + permissions.size() +
                ", users=" + users.size() +
                '}';
    }

    /**
     * Enum pour les rôles système par défaut
     */
    public enum DefaultRole {
        SUPER_ADMIN("Super Administrateur", "Tous les droits, y compris la gestion des rôles et permissions", 0, true),
        ADMIN_GENERAL("Administrateur Général", "Configuration globale du système", 1, false),
        ADMIN("Administrateur", "Gestion opérationnelle du système", 2, false),
        DRH("Directeur des Ressources Humaines", "Gestion complète des ressources humaines", 3, false),
        RH("Responsable RH", "Gestion des employés, congés, contrats", 4, false),
        PERSONNEL_MANAGER("Manager du Personnel", "Gestion des équipes et approbations", 5, false),
        EMPLOYE("Employé", "Accès de base aux informations personnelles", 6, false),
        GUEST("Invité", "Accès limité, souvent pour les candidats", 7, false);

        private final String displayName;
        private final String description;
        private final int level;
        private final boolean isSystem;

        DefaultRole(String displayName, String description, int level, boolean isSystem) {
            this.displayName = displayName;
            this.description = description;
            this.level = level;
            this.isSystem = isSystem;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }

        public int getLevel() {
            return level;
        }

        public boolean isSystem() {
            return isSystem;
        }


        // Relation avec User (Many-to-Many)
        @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
        private Set<User> users = new HashSet<>();
    }
}