package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un département dans l'organisation.
 * Permet une gestion hiérarchique des départements avec :
 * - Arborescence (départements parents/enfants)
 * - Responsable de département
 * - Centres de coût et codes budgétaires
 * - Localisation géographique
 * - Audit des modifications
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom unique du département
     */
    @Column(unique = true, nullable = false, length = 100)
    private String name;

    /**
     * Description détaillée du département
     */
    @Column(length = 500)
    private String description;

    /**
     * Code du centre de coût associé
     */
    @Column(name = "cost_center", length = 50, unique = true)
    private String costCenter;

    /**
     * Code budgétaire du département
     */
    @Column(name = "budget_code", length = 50)
    private String budgetCode;

    /**
     * Localisation physique du département
     */
    @Column(length = 100)
    private String location;

    /**
     * Pays du département (code ISO sur 2 caractères)
     */
    @Column(name = "country_code", length = 2)
    private String countryCode = "CM"; // Cameroun par défaut

    /**
     * Ville du département
     */
    @Column(length = 100)
    private String city;


    /**
     * Adresse complète du département
     */
    @Column(length = 255)
    private String address;

    /**
     * Indicatif téléphonique
     */
    @Column(name = "phone_code", length = 10)
    private String phoneCode;

    /**
     * Numéro de téléphone
     */
    @Column(length = 20)
    private String phone;

    /**
     * Email du département
     */
    @Column(length = 100)
    private String email;

    /**
     * Statut du département (ACTIF/INACTIF)
     */
    @Column(name = "status", length = 20)
    @Enumerated(EnumType.STRING)
    private DepartmentStatus status = DepartmentStatus.ACTIF;

    /**
     * Indicateur si le département est actif
     */
    @Column(name = "is_active")
    private boolean isActive = true;

    /**
     * Date de création du département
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
     * Utilisateur qui a créé le département
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * Utilisateur qui a modifié le département en dernier
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Département parent (pour la hiérarchie)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Department parent;

    /**
     * Liste des sous-départements
     */
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Department> subDepartments = new ArrayList<>();

    /**
     * Responsable du département (utilisateur)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_of_department_id")
    private User headOfDepartment;

    /**
     * Liste des employés appartenant à ce département
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Employee> employees = new ArrayList<>();

    /**
     * Liste des contrats associés à ce département
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Contract> contracts = new ArrayList<>();

    /**
     * Niveau hiérarchique (calculé dynamiquement)
     */
    @Transient
    private int level;

    /**
     * Chemin complet dans la hiérarchie (ex: "DG/RH/Administration")
     */
    @Transient
    private String fullPath;

    /**
     * Méthode pour calculer le niveau hiérarchique
     */
    public int getLevel() {
        if (this.parent == null) {
            return 0;
        }
        return this.parent.getLevel() + 1;
    }

    /**
     * Méthode pour obtenir le chemin complet dans la hiérarchie
     */
    public String getFullPath() {
        if (this.parent == null) {
            return this.name;
        }
        return this.parent.getFullPath() + " / " + this.name;
    }

    /**
     * Statut possible d'un département
     */
    public enum DepartmentStatus {
        ACTIF, INACTIF, EN_RESTRUCTURATION, FUSIONNE, SUSPENDU
    }

    /**
     * Méthode pour ajouter un sous-département
     */
    public void addSubDepartment(Department subDepartment) {
        subDepartment.setParent(this);
        this.subDepartments.add(subDepartment);
    }

    /**
     * Méthode pour supprimer un sous-département
     */
    public void removeSubDepartment(Department subDepartment) {
        subDepartment.setParent(null);
        this.subDepartments.remove(subDepartment);
    }

    /**
     * Méthode pour vérifier si le département a des sous-départements
     */
    public boolean hasSubDepartments() {
        return !this.subDepartments.isEmpty();
    }

    /**
     * Méthode pour obtenir tous les employés (y compris ceux des sous-départements)
     */
    public List<Employee> getAllEmployees() {
        List<Employee> allEmployees = new ArrayList<>(this.employees);
        for (Department subDept : this.subDepartments) {
            allEmployees.addAll(subDept.getAllEmployees());
        }
        return allEmployees;
    }

    /**
     * Méthode pour obtenir le nombre total d'employés
     */
    public int getEmployeeCount() {
        return this.getAllEmployees().size();
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", costCenter='" + costCenter + '\'' +
                ", status=" + status +
                ", isActive=" + isActive +
                ", parent=" + (parent != null ? parent.getName() : "null") +
                ", headOfDepartment=" + (headOfDepartment != null ? headOfDepartment.getUsername() : "null") +
                '}';
    }
}