package com.todayholding.sirh.config;

import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import com.todayholding.sirh.util.MatriculeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Initialise les données de base de l'application (rôles, permissions, utilisateurs, etc.).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialiser les permissions
        initPermissions();

        // Initialiser les rôles
        initRoles();

        // Initialiser les utilisateurs
        initUsers();

        // Initialiser les départements
        initDepartments();

        // Initialiser les employés
        initEmployees();
    }

    private void initPermissions() {
        // Vérifier si des permissions existent déjà
        if (permissionRepository.count() > 0) {
            return;
        }

        // Créer les permissions par catégorie
        List<Permission> permissions = new ArrayList<>();

        // Permissions pour les Employés
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.EMPLOYEE,
                "/api/employees",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE, Permission.Action.EXPORT
        ));

        // Permissions pour les Contrats
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.CONTRACT,
                "/api/contracts",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE, Permission.Action.EXPORT
        ));

        // Permissions pour les Congés
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.LEAVE,
                "/api/leaves",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.APPROVE, Permission.Action.REJECT
        ));

        // Permissions pour la Paie
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.PAYROLL,
                "/api/payrolls",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE, Permission.Action.EXPORT
        ));

        // Permissions pour les Pointages
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.TIME_ENTRY,
                "/api/time-entries",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE, Permission.Action.EXPORT
        ));

        // Permissions pour les Documents
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.DOCUMENT,
                "/api/documents",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE
        ));

        // Permissions pour les Départements
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.DEPARTMENT,
                "/api/departments",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE
        ));

        // Permissions pour les Rôles
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.ROLE,
                "/api/roles",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE
        ));

        // Permissions pour les Permissions
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.PERMISSION,
                "/api/permissions",
                Permission.Action.READ, Permission.Action.WRITE
        ));

        // Permissions pour les Paramètres
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.SETTINGS,
                "/api/settings",
                Permission.Action.READ, Permission.Action.WRITE
        ));

        // Permissions pour les Notifications
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.NOTIFICATION,
                "/api/notifications",
                Permission.Action.READ, Permission.Action.WRITE
        ));

        // Permissions pour les Rapports
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.REPORT,
                "/api/reports",
                Permission.Action.READ, Permission.Action.WRITE
        ));

        // Permissions pour les Workflows
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.WORKFLOW,
                "/api/workflows",
                Permission.Action.READ, Permission.Action.WRITE, Permission.Action.DELETE
        ));

        // Permissions pour les Audit Logs
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.AUDIT_LOG,
                "/api/audit-logs",
                Permission.Action.READ
        ));

        // Permissions pour les Intégrations
        permissions.addAll(createPermissionsForCategory(
                Permission.Category.INTEGRATION,
                "/api/integrations",
                Permission.Action.READ, Permission.Action.WRITE
        ));

        // Sauvegarder toutes les permissions
        permissionRepository.saveAll(permissions);
    }

    private List<Permission> createPermissionsForCategory(
            Permission.Category category,
            String resource,
            Permission.Action... actions) {
        return Arrays.stream(actions)
                .map(action -> Permission.builder()
                        .name(category.name() + "_" + action.name())
                        .description("Permission pour " + action.getDisplayName() +
                                " sur " + category.getDisplayName())
                        .category(category.name())
                        .resource(resource)
                        .action(action.name())
                        .isActive(true)
                        .createdBy("SYSTEM")
                        .build())
                .collect(Collectors.toList());
    }

    private void initRoles() {
        // Vérifier si des rôles existent déjà
        if (roleRepository.count() > 0) {
            return;
        }

        // Récupérer toutes les permissions
        List<Permission> allPermissions = permissionRepository.findAll();

        // Créer les rôles par défaut
        for (Role.DefaultRole defaultRole : Role.DefaultRole.values()) {
            Role role = Role.builder()
                    .name(defaultRole.name())
                    .description(defaultRole.getDescription())
                    .isSystem(defaultRole.isSystem())
                    .level(defaultRole.getLevel())
                    .isActive(true)
                    .createdBy("SYSTEM")
                    .build();

            // Ajouter les permissions appropriées selon le rôle
            switch (defaultRole) {
                case SUPER_ADMIN:
                    // Tous les droits
                    role.setPermissions(new HashSet<>(allPermissions));
                    break;
                case ADMIN_GENERAL:
                    // Tous les droits sauf la gestion des rôles système
                    role.setPermissions(allPermissions.stream()
                            .filter(p -> !p.getName().startsWith("ROLE_") || !p.getAction().equals(Permission.Action.DELETE.name()))
                            .collect(Collectors.toSet()));
                    break;
                case ADMIN:
                    // Droits de gestion (sauf SUPER_ADMIN et ADMIN_GENERAL)
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(
                                    Permission.Category.EMPLOYEE.name(),    // Convertir en String
                                    Permission.Category.CONTRACT.name(),
                                    Permission.Category.LEAVE.name(),
                                    Permission.Category.PAYROLL.name(),
                                    Permission.Category.TIME_ENTRY.name(),
                                    Permission.Category.DOCUMENT.name(),
                                    Permission.Category.DEPARTMENT.name(),
                                    Permission.Category.REPORT.name()
                            ),
                            Set.of(
                                    Permission.Action.READ.name(),         // Convertir en String
                                    Permission.Action.WRITE.name(),
                                    Permission.Action.DELETE.name(),
                                    Permission.Action.EXPORT.name()
                            )
                    ));
                    break;
                case DRH:
                    // Droits RH (Employés, Contrats, Congés, Paie, Départements)
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(
                                    Permission.Category.EMPLOYEE.name(),
                                    Permission.Category.CONTRACT.name(),
                                    Permission.Category.LEAVE.name(),
                                    Permission.Category.PAYROLL.name(),
                                    Permission.Category.DEPARTMENT.name(),
                                    Permission.Category.REPORT.name()
                            ),
                            Set.of(
                                    Permission.Action.READ.name(),
                                    Permission.Action.WRITE.name(),
                                    Permission.Action.APPROVE.name(),
                                    Permission.Action.REJECT.name()
                            )
                    ));
                    break;
                case RH:
                    // Droits RH limités
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(
                                    Permission.Category.EMPLOYEE.name(),
                                    Permission.Category.LEAVE.name(),
                                    Permission.Category.CONTRACT.name(),
                                    Permission.Category.REPORT.name()
                            ),
                            Set.of(
                                    Permission.Action.READ.name(),
                                    Permission.Action.WRITE.name()
                            )
                    ));
                    break;
                case PERSONNEL_MANAGER:
                    // Droits de manager (Approbation des congés, visualisation des employés de son équipe)
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(
                                    Permission.Category.LEAVE.name(),
                                    Permission.Category.TIME_ENTRY.name(),
                                    Permission.Category.EMPLOYEE.name()
                            ),
                            Set.of(
                                    Permission.Action.READ.name(),
                                    Permission.Action.APPROVE.name(),
                                    Permission.Action.REJECT.name()
                            )
                    ));
                    break;
                case EMPLOYE:
                    // Droits de base (visualisation de ses propres données)
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(
                                    Permission.Category.EMPLOYEE.name(),
                                    Permission.Category.LEAVE.name(),
                                    Permission.Category.TIME_ENTRY.name(),
                                    Permission.Category.PAYROLL.name()
                            ),
                            Set.of(Permission.Action.READ.name())
                    ));
                    break;
                case GUEST:
                    // Droits très limités
                    role.setPermissions(filterPermissions(allPermissions,
                            Set.of(Permission.Category.EMPLOYEE.name()),
                            Set.of(Permission.Action.READ.name())
                    ));
                    break;

            }

            roleRepository.save(role);
        }
    }

    private Set<Permission> filterPermissions(List<Permission> permissions, Set<String> categories, Set<String> actions) {
        return permissions.stream()
                .filter(p -> categories.contains(p.getCategory()) && actions.contains(p.getAction()))
                .collect(Collectors.toSet());
    }

    private void initUsers() {
        // Vérifier si des utilisateurs existent déjà
        if (userRepository.count() > 0) {
            return;
        }

        // Récupérer les rôles
        Role superAdminRole = roleRepository.findByName(Role.DefaultRole.SUPER_ADMIN.name()).orElseThrow();
        Role adminGeneralRole = roleRepository.findByName(Role.DefaultRole.ADMIN_GENERAL.name()).orElseThrow();
        Role drhRole = roleRepository.findByName(Role.DefaultRole.DRH.name()).orElseThrow();
        Role rhRole = roleRepository.findByName(Role.DefaultRole.RH.name()).orElseThrow();
        Role employeeRole = roleRepository.findByName(Role.DefaultRole.EMPLOYE.name()).orElseThrow();

        // Créer l'utilisateur super admin
        User superAdmin = User.builder()
                .username("superadmin")
                .email("superadmin@todayholding.com")
                .password(passwordEncoder.encode("SuperAdmin123!@#"))
                .firstName("Super")
                .lastName("Admin")
                .isActive(true)
                .is2faEnabled(false)
                .createdBy("SYSTEM")
                .build();
        superAdmin.addRole(superAdminRole);
        userRepository.save(superAdmin);

        // Créer l'utilisateur admin général
        User adminGeneral = User.builder()
                .username("admingeneral")
                .email("admingeneral@todayholding.com")
                .password(passwordEncoder.encode("AdminGeneral123!@#"))
                .firstName("Admin")
                .lastName("Général")
                .isActive(true)
                .is2faEnabled(false)
                .createdBy("SYSTEM")
                .build();
        adminGeneral.addRole(adminGeneralRole);
        userRepository.save(adminGeneral);

        // Créer l'utilisateur DRH
        User drhUser = User.builder()
                .username("drh")
                .email("drh@todayholding.com")
                .password(passwordEncoder.encode("Drh123!@#"))
                .firstName("Jean")
                .lastName("Dupont")
                .isActive(true)
                .is2faEnabled(false)
                .createdBy("SYSTEM")
                .build();
        drhUser.addRole(drhRole);
        userRepository.save(drhUser);

        // Créer l'utilisateur RH
        User rhUser = User.builder()
                .username("rh")
                .email("rh@todayholding.com")
                .password(passwordEncoder.encode("Rh123!@#"))
                .firstName("Marie")
                .lastName("Martin")
                .isActive(true)
                .is2faEnabled(false)
                .createdBy("SYSTEM")
                .build();
        rhUser.addRole(rhRole);
        userRepository.save(rhUser);
    }

    private void initDepartments() {
        // Vérifier si des départements existent déjà
        if (departmentRepository.count() > 0) {
            return;
        }

        // Créer le département racine
        Department rootDepartment = Department.builder()
                .name("Direction Générale")
                .description("Direction Générale de l'entreprise")
                .costCenter("DG001")
                .budgetCode("BUD-DG-2024")
                .location("Siège Social")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222222")
                .email("dg@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(rootDepartment);

        // Créer des sous-départements
        Department rhDepartment = Department.builder()
                .name("Ressources Humaines")
                .description("Département des Ressources Humaines")
                .costCenter("RH001")
                .budgetCode("BUD-RH-2024")
                .location("Siège Social - Étage 2")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222223")
                .email("rh@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .parent(rootDepartment)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(rhDepartment);

        Department financeDepartment = Department.builder()
                .name("Finance")
                .description("Département Finance et Comptabilité")
                .costCenter("FIN001")
                .budgetCode("BUD-FIN-2024")
                .location("Siège Social - Étage 1")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222224")
                .email("finance@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .parent(rootDepartment)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(financeDepartment);

        Department itDepartment = Department.builder()
                .name("Informatique")
                .description("Département Informatique")
                .costCenter("IT001")
                .budgetCode("BUD-IT-2024")
                .location("Siège Social - Étage 3")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222225")
                .email("it@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .parent(rootDepartment)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(itDepartment);

        // Créer des sous-sous-départements pour RH
        Department administrationDept = Department.builder()
                .name("Administration")
                .description("Service d'Administration du Personnel")
                .costCenter("RH-ADM-001")
                .budgetCode("BUD-RH-ADM-2024")
                .location("Siège Social - Étage 2")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222226")
                .email("admin@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .parent(rhDepartment)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(administrationDept);

        Department recruitmentDept = Department.builder()
                .name("Recrutement")
                .description("Service de Recrutement")
                .costCenter("RH-REC-001")
                .budgetCode("BUD-RH-REC-2024")
                .location("Siège Social - Étage 2")
                .countryCode("CM")
                .city("Yaoundé")
                .address("BP 12345, Yaoundé, Cameroun")
                .phoneCode("+237")
                .phone("222222227")
                .email("recrutement@todayholding.com")
                .status(Department.DepartmentStatus.ACTIF)
                .isActive(true)
                .parent(rhDepartment)
                .createdBy("SYSTEM")
                .build();
        departmentRepository.save(recruitmentDept);
    }

    private void initEmployees() {
        // Vérifier si des employés existent déjà
        if (employeeRepository.count() > 0) {
            return;
        }

        // Récupérer les utilisateurs et départements
        User superAdminUser = userRepository.findByUsername("superadmin").orElseThrow();
        User drhUser = userRepository.findByUsername("drh").orElseThrow();
        User rhUser = userRepository.findByUsername("rh").orElseThrow();

        Department dgDepartment = departmentRepository.findByName("Direction Générale").orElseThrow();
        Department rhDepartment = departmentRepository.findByName("Ressources Humaines").orElseThrow();
        Department financeDepartment = departmentRepository.findByName("Finance").orElseThrow();
        Department itDepartment = departmentRepository.findByName("Informatique").orElseThrow();

        // Créer l'employé pour superadmin
        Employee superAdminEmployee = Employee.builder()
                .matricule(MatriculeGenerator.generateMatricule())
                .firstName("Super")
                .lastName("Admin")
                .dob(LocalDate.of(1980, 5, 15))
                .contact("+237699999999")
                .address("Yaoundé, Cameroun")
                .service("Direction Générale")
                .position("Super Administrateur")
                .hireDate(LocalDate.now())
                .status("ACTIF")
                .direction("Direction Générale")
                .department(dgDepartment)
                .user(superAdminUser)
                .gender("M")
                .maritalStatus("MARIE")
                .nationality("Camerounaise")
                .identityNumber("NI123456789")
                .identityExpiryDate(LocalDate.of(2030, 12, 31))
                .emergencyContactName("Jean Dupont")
                .emergencyContactPhone("+237688888888")
                .bloodGroup("O+")
                .createdBy("SYSTEM")
                .build();
        employeeRepository.save(superAdminEmployee);

        // Créer l'employé pour DRH
        Employee drhEmployee = Employee.builder()
                .matricule(MatriculeGenerator.generateMatricule())
                .firstName("Jean")
                .lastName("Dupont")
                .dob(LocalDate.of(1975, 8, 20))
                .contact("+237677777777")
                .address("Yaoundé, Cameroun")
                .service("Ressources Humaines")
                .position("Directeur des Ressources Humaines")
                .hireDate(LocalDate.now().minusYears(5))
                .status("ACTIF")
                .direction("Direction Générale")
                .department(rhDepartment)
                .user(drhUser)
                .gender("M")
                .maritalStatus("MARIE")
                .nationality("Camerounaise")
                .identityNumber("NI987654321")
                .identityExpiryDate(LocalDate.of(2029, 12, 31))
                .emergencyContactName("Marie Dupont")
                .emergencyContactPhone("+237666666666")
                .bloodGroup("A+")
                .createdBy("SYSTEM")
                .build();
        employeeRepository.save(drhEmployee);

        // Créer l'employé pour RH
        Employee rhEmployee = Employee.builder()
                .matricule(MatriculeGenerator.generateMatricule())
                .firstName("Marie")
                .lastName("Martin")
                .dob(LocalDate.of(1985, 3, 10))
                .contact("+237655555555")
                .address("Yaoundé, Cameroun")
                .service("Ressources Humaines")
                .position("Responsable RH")
                .hireDate(LocalDate.now().minusYears(3))
                .status("ACTIF")
                .direction("Direction Générale")
                .department(rhDepartment)
                .user(rhUser)
                .gender("F")
                .maritalStatus("CELIBATAIRE")
                .nationality("Camerounaise")
                .identityNumber("NI555555555")
                .identityExpiryDate(LocalDate.of(2030, 6, 30))
                .emergencyContactName("Pierre Martin")
                .emergencyContactPhone("+237644444444")
                .bloodGroup("B+")
                .createdBy("SYSTEM")
                .build();
        employeeRepository.save(rhEmployee);

        // Créer d'autres employés pour tester
        for (int i = 1; i <= 10; i++) {
            User user = User.builder()
                    .username("employee" + i)
                    .email("employee" + i + "@todayholding.com")
                    .password(passwordEncoder.encode("Employee" + i + "123!@#"))
                    .firstName("Employé" + i)
                    .lastName("Test")
                    .isActive(true)
                    .is2faEnabled(false)
                    .createdBy("SYSTEM")
                    .build();
            user.addRole(employeeRole);
            userRepository.save(user);

            Department department = i % 2 == 0 ? rhDepartment : (i % 3 == 0 ? financeDepartment : itDepartment);

            Employee employee = Employee.builder()
                    .matricule(MatriculeGenerator.generateMatricule())
                    .firstName("Employé" + i)
                    .lastName("Test")
                    .dob(LocalDate.of(1990 + (i % 5), 1 + (i % 11), 1 + (i % 27)))
                    .contact("+2376111111" + String.format("%02d", i))
                    .address("Yaoundé, Cameroun")
                    .service(department.getName())
                    .position("Employé")
                    .hireDate(LocalDate.now().minusMonths(i * 3))
                    .status("ACTIF")
                    .direction(department.getParent() != null ? department.getParent().getName() : department.getName())
                    .department(department)
                    .user(user)
                    .gender(i % 2 == 0 ? "M" : "F")
                    .maritalStatus(i % 3 == 0 ? "MARIE" : "CELIBATAIRE")
                    .nationality("Camerounaise")
                    .identityNumber("NI" + String.format("%09d", i * 123456))
                    .identityExpiryDate(LocalDate.of(2028 + (i % 3), 12, 31))
                    .emergencyContactName("Contact " + i)
                    .emergencyContactPhone("+2376222222" + String.format("%02d", i))
                    .bloodGroup(i % 4 == 0 ? "O+" : (i % 4 == 1 ? "A+" : (i % 4 == 2 ? "B+" : "AB+")))
                    .createdBy("SYSTEM")
                    .build();
            employeeRepository.save(employee);
        }
    }
}