package com.todayholding.sirh.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Modèle pour les permissions du système.
 * Permet une gestion fine des droits d'accès (RBAC avancé).
 */
@Entity
@Table(name = "permissions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique de la permission (ex: EMPLOYEE_READ, CONTRACT_WRITE)
     */
    @NotBlank(message = "Le nom de la permission est requis")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Description de la permission
     */
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    /**
     * Catégorie de la permission (ex: EMPLOYEE, CONTRACT, PAYROLL)
     */
    @NotBlank(message = "La catégorie est requise")
    @Size(max = 50, message = "La catégorie ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    private String category;

    /**
     * Ressource concernée (ex: /api/employees, /api/contracts)
     */
    @NotBlank(message = "La ressource est requise")
    @Size(max = 100, message = "La ressource ne doit pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String resource;

    /**
     * Action autorisée (ex: READ, WRITE, DELETE, EXPORT)
     */
    @NotBlank(message = "L'action est requise")
    @Size(max = 50, message = "L'action ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    private String action;

    /**
     * Statut de la permission (active/inactive)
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
     * Utilisateur qui a créé la permission
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié la permission en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Rôles associés à cette permission (relation Many-to-Many)
     */
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * Méthode pour ajouter un rôle
     */
    public void addRole(Role role) {
        this.roles.add(role);
        role.getPermissions().add(this);
    }

    /**
     * Méthode pour supprimer un rôle
     */
    public void removeRole(Role role) {
        this.roles.remove(role);
        role.getPermissions().remove(this);
    }

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    /**
     * Enum pour les actions standard
     */
    public enum Action {
        READ, WRITE, DELETE, EXPORT, IMPORT, APPROVE, REJECT, VIEW, EDIT, MANAGE;
        @Column(nullable = false, unique = true)
        private String name;
        @Column
        private String displayName;  // Ajoutez ce champ
        // Méthode pour obtenir le nom d'affichage
        public String getDisplayName() {
            return this.displayName != null ? this.displayName : this.name;
        }

        @Column
        private String description;


    }




    /**
     * Enum pour les catégories standard
     */
    public enum Category {
        EMPLOYEE, CONTRACT, LEAVE, PAYROLL, TIME_ENTRY, DOCUMENT,
        DEPARTMENT, ROLE, PERMISSION, SETTINGS, NOTIFICATION, REPORT,
        WORKFLOW, INTEGRATION, AUDIT_LOG;

        @Column(nullable = false, unique = true)
        private String name;

        @Column
        private String displayName;  // Ajoutez ce champ



        // Méthode pour obtenir le nom d'affichage
        public String getDisplayName() {
            return this.displayName != null ? this.displayName : this.name;
        }
}}