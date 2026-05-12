package com.todayholding.sirh.service;

import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.Leave;
import com.todayholding.sirh.model.Payroll;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DocumentRepository documentRepository;

    /**
     * Récupère les statistiques globales du système.
     */
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques des employés
        long totalEmployees = employeeRepository.count();
        long activeEmployees = employeeRepository.countByStatus("ACTIF");
        long inactiveEmployees = totalEmployees - activeEmployees;

        // Statistiques des départements
        long totalDepartments = departmentRepository.count();

        // Statistiques des utilisateurs
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByIsActiveTrue();

        // Statistiques des contrats
        long totalContracts = contractRepository.count();
        long activeContracts = contractRepository.countByStatus("ACTIF");

        // Statistiques des congés
        long totalLeaves = leaveRepository.count();
        long approvedLeaves = leaveRepository.countByStatus("APPROUVÉ");
        long pendingLeaves = leaveRepository.countByStatus("EN_ATTENTE");

        // Statistiques des paies
        long totalPayrolls = payrollRepository.count();

        // Statistiques des pointages
        long totalTimeEntries = timeEntryRepository.count();

        // Statistiques des documents
        long totalDocuments = documentRepository.count();

        stats.put("employees", Map.of(
                "total", totalEmployees,
                "active", activeEmployees,
                "inactive", inactiveEmployees
        ));
        stats.put("departments", totalDepartments);
        stats.put("users", Map.of(
                "total", totalUsers,
                "active", activeUsers
        ));
        stats.put("contracts", Map.of(
                "total", totalContracts,
                "active", activeContracts
        ));
        stats.put("leaves", Map.of(
                "total", totalLeaves,
                "approved", approvedLeaves,
                "pending", pendingLeaves
        ));
        stats.put("payrolls", totalPayrolls);
        stats.put("timeEntries", totalTimeEntries);
        stats.put("documents", totalDocuments);

        return stats;
    }

    /**
     * Récupère les statistiques des employés.
     */
    public Map<String, Object> getEmployeeStats(Long departmentId, String status) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<Employee> employees;
        if (departmentId != null && status != null) {
            employees = employeeRepository.findByDepartmentIdAndStatus(departmentId, status);
        } else if (departmentId != null) {
            employees = employeeRepository.findByDepartmentId(departmentId);
        } else if (status != null) {
            employees = employeeRepository.findByStatus(status);
        } else {
            employees = employeeRepository.findAll();
        }

        long totalEmployees = employees.size();

        // Statistiques par genre
        Map<String, Long> employeesByGender = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getGender,
                        Collectors.counting()
                ));

        // Statistiques par état civil
        Map<String, Long> employeesByMaritalStatus = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getMaritalStatus,
                        Collectors.counting()
                ));

        // Statistiques par nationalité
        Map<String, Long> employeesByNationality = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getNationality,
                        Collectors.counting()
                ));

        // Statistiques par poste
        Map<String, Long> employeesByPosition = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getPosition,
                        Collectors.counting()
                ));

        // Statistiques par service
        Map<String, Long> employeesByService = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getService,
                        Collectors.counting()
                ));

        // Statistiques par direction
        Map<String, Long> employeesByDirection = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDirection,
                        Collectors.counting()
                ));

        // Ancienneté moyenne
        double avgTenure = employees.stream()
                .mapToLong(employee -> {
                    LocalDate hireDate = employee.getHireDate();
                    return hireDate != null ?
                            java.time.temporal.ChronoUnit.YEARS.between(hireDate, LocalDate.now()) : 0;
                })
                .average()
                .orElse(0.0);

        stats.put("totalEmployees", totalEmployees);
        stats.put("employeesByGender", employeesByGender);
        stats.put("employeesByMaritalStatus", employeesByMaritalStatus);
        stats.put("employeesByNationality", employeesByNationality);
        stats.put("employeesByPosition", employeesByPosition);
        stats.put("employeesByService", employeesByService);
        stats.put("employeesByDirection", employeesByDirection);
        stats.put("avgTenureYears", avgTenure);

        return stats;
    }

    /**
     * Récupère les statistiques des congés.
     */
    public Map<String, Object> getLeaveStats(
            String type, String status, Long departmentId, LocalDate startDate, LocalDate endDate) {

        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<Leave> leaves;
        if (type != null && status != null && departmentId != null && startDate != null && endDate != null) {
            leaves = leaveRepository.findByTypeAndStatusAndDepartmentIdAndStartDateBetween(
                    type, status, departmentId, startDate, endDate);
        } else if (type != null && status != null && departmentId != null) {
            leaves = leaveRepository.findByTypeAndStatusAndDepartmentId(type, status, departmentId);
        } else if (type != null && status != null) {
            leaves = leaveRepository.findByTypeAndStatus(type, status);
        } else if (type != null) {
            leaves = leaveRepository.findByType(type);
        } else if (status != null) {
            leaves = leaveRepository.findByStatus(status);
        } else if (departmentId != null) {
            leaves = leaveRepository.findByDepartmentId(departmentId);
        } else if (startDate != null && endDate != null) {
            leaves = leaveRepository.findByStartDateBetween(startDate, endDate);
        } else {
            leaves = leaveRepository.findAll();
        }

        long totalLeaves = leaves.size();

        // Statistiques par type
        Map<String, Long> leavesByType = leaves.stream()
                .collect(Collectors.groupingBy(
                        Leave::getType,
                        Collectors.counting()
                ));

        // Statistiques par statut
        Map<String, Long> leavesByStatus = leaves.stream()
                .collect(Collectors.groupingBy(
                        Leave::getStatus,
                        Collectors.counting()
                ));

        // Statistiques par département
        Map<String, Long> leavesByDepartment = leaves.stream()
                .collect(Collectors.groupingBy(
                        leave -> leave.getEmployee().getDepartment().getName(),
                        Collectors.counting()
                ));

        // Durée totale des congés (en jours)
        double totalLeaveDays = leaves.stream()
                .mapToDouble(Leave::getDuration)
                .sum();

        // Durée moyenne des congés (en jours)
        double avgLeaveDays = totalLeaves > 0 ? totalLeaveDays / totalLeaves : 0;

        stats.put("totalLeaves", totalLeaves);
        stats.put("totalLeaveDays", totalLeaveDays);
        stats.put("avgLeaveDays", avgLeaveDays);
        stats.put("leavesByType", leavesByType);
        stats.put("leavesByStatus", leavesByStatus);
        stats.put("leavesByDepartment", leavesByDepartment);

        return stats;
    }

    /**
     * Récupère les statistiques de paie.
     */
    public Map<String, Object> getPayrollStats(Long departmentId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<Payroll> payrolls;
        if (departmentId != null && startDate != null && endDate != null) {
            payrolls = payrollRepository.findByDepartmentIdAndMonthBetween(
                    departmentId, startDate, endDate);
        } else if (departmentId != null) {
            payrolls = payrollRepository.findByDepartmentId(departmentId);
        } else if (startDate != null && endDate != null) {
            payrolls = payrollRepository.findByMonthBetween(startDate, endDate);
        } else {
            payrolls = payrollRepository.findAll();
        }

        long totalPayrolls = payrolls.size();

        // Montant total des salaires bruts
        double totalGrossSalary = payrolls.stream()
                .mapToDouble(Payroll::getGrossSalary)
                .sum();

        // Montant total des salaires nets
        double totalNetSalary = payrolls.stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum();

        // Montant total des taxes
        double totalTaxes = payrolls.stream()
                .mapToDouble(Payroll::getTotalTaxes)
                .sum();

        // Montant total des cotisations sociales
        double totalSocialContributions = payrolls.stream()
                .mapToDouble(Payroll::getTotalSocialContributions)
                .sum();

        // Statistiques par département
        Map<String, Double> grossSalaryByDepartment = payrolls.stream()
                .collect(Collectors.groupingBy(
                        payroll -> payroll.getEmployee().getDepartment().getName(),
                        Collectors.summingDouble(Payroll::getGrossSalary)
                ));

        // Statistiques par mois
        Map<String, Double> grossSalaryByMonth = payrolls.stream()
                .collect(Collectors.groupingBy(
                        Payroll::getMonth,
                        Collectors.summingDouble(Payroll::getGrossSalary)
                ));

        stats.put("totalPayrolls", totalPayrolls);
        stats.put("totalGrossSalary", totalGrossSalary);
        stats.put("totalNetSalary", totalNetSalary);
        stats.put("totalTaxes", totalTaxes);
        stats.put("totalSocialContributions", totalSocialContributions);
        stats.put("avgGrossSalary", totalPayrolls > 0 ? totalGrossSalary / totalPayrolls : 0);
        stats.put("avgNetSalary", totalPayrolls > 0 ? totalNetSalary / totalPayrolls : 0);
        stats.put("grossSalaryByDepartment", grossSalaryByDepartment);
        stats.put("grossSalaryByMonth", grossSalaryByMonth);

        return stats;
    }

    /**
     * Récupère les statistiques des pointages.
     */
    public Map<String, Object> getTimeEntryStats(Long departmentId, Long employeeId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<TimeEntry> timeEntries;
        if (employeeId != null && startDate != null && endDate != null) {
            timeEntries = timeEntryRepository.findByEmployeeIdAndStartTimeBetween(
                    employeeId, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        } else if (departmentId != null && startDate != null && endDate != null) {
            timeEntries = timeEntryRepository.findByDepartmentIdAndStartTimeBetween(
                    departmentId, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        } else if (employeeId != null) {
            timeEntries = timeEntryRepository.findByEmployeeId(employeeId);
        } else if (departmentId != null) {
            timeEntries = timeEntryRepository.findByDepartmentId(departmentId);
        } else if (startDate != null && endDate != null) {
            timeEntries = timeEntryRepository.findByStartTimeBetween(
                    startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        } else {
            timeEntries = timeEntryRepository.findAll();
        }

        long totalEntries = timeEntries.size();

        // Heures totales travaillées
        long totalHours = timeEntries.stream()
                .mapToLong(timeEntry -> timeEntry.getDuration().toHours())
                .sum();

        // Minutes totales travaillées (modulo 60)
        long totalMinutes = timeEntries.stream()
                .mapToLong(timeEntry -> timeEntry.getDuration().toMinutes() % 60)
                .sum();

        // Statistiques par jour
        Map<String, Long> entriesByDay = timeEntries.stream()
                .collect(Collectors.groupingBy(
                        timeEntry -> timeEntry.getStartTime().toLocalDate().toString(),
                        Collectors.summingLong(value -> 1)
                ));

        // Statistiques par type
        Map<String, Long> entriesByType = timeEntries.stream()
                .collect(Collectors.groupingBy(
                        TimeEntry::getType,
                        Collectors.summingLong(value -> 1)
                ));

        // Statistiques par employé (si département spécifié)
        if (departmentId != null) {
            Map<String, Long> entriesByEmployee = timeEntries.stream()
                    .collect(Collectors.groupingBy(
                            timeEntry -> {
                                Employee employee = employeeRepository.findById(timeEntry.getEmployeeId())
                                        .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
                                return employee.getFirstName() + " " + employee.getLastName();
                            },
                            Collectors.summingLong(value -> 1)
                    ));
            stats.put("entriesByEmployee", entriesByEmployee);
        }

        stats.put("totalEntries", totalEntries);
        stats.put("totalHours", totalHours);
        stats.put("totalMinutes", totalMinutes);
        stats.put("totalDuration", totalHours + "h " + totalMinutes + "m");
        stats.put("entriesByDay", entriesByDay);
        stats.put("entriesByType", entriesByType);

        return stats;
    }

    /**
     * Récupère les statistiques des contrats.
     */
    public Map<String, Object> getContractStats(
            String type, String status, Long departmentId, LocalDate expiryDate) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<Contract> contracts;
        if (type != null && status != null && departmentId != null && expiryDate != null) {
            contracts = contractRepository.findByTypeAndStatusAndDepartmentIdAndEndDate(
                    type, status, departmentId, expiryDate);
        } else if (type != null && status != null && departmentId != null) {
            contracts = contractRepository.findByTypeAndStatusAndDepartmentId(type, status, departmentId);
        } else if (type != null && status != null) {
            contracts = contractRepository.findByTypeAndStatus(type, status);
        } else if (type != null) {
            contracts = contractRepository.findByType(type);
        } else if (status != null) {
            contracts = contractRepository.findByStatus(status);
        } else if (departmentId != null) {
            contracts = contractRepository.findByDepartmentId(departmentId);
        } else if (expiryDate != null) {
            contracts = contractRepository.findByEndDate(expiryDate);
        } else {
            contracts = contractRepository.findAll();
        }

        long totalContracts = contracts.size();

        // Statistiques par type
        Map<String, Long> contractsByType = contracts.stream()
                .collect(Collectors.groupingBy(
                        Contract::getType,
                        Collectors.counting()
                ));

        // Statistiques par statut
        Map<String, Long> contractsByStatus = contracts.stream()
                .collect(Collectors.groupingBy(
                        Contract::getStatus,
                        Collectors.counting()
                ));

        // Statistiques par département
        Map<String, Long> contractsByDepartment = contracts.stream()
                .collect(Collectors.groupingBy(
                        contract -> contract.getDepartment().getName(),
                        Collectors.counting()
                ));

        // Contrats expirant bientôt (dans les 30 jours)
        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        long expiringSoonContracts = contracts.stream()
                .filter(contract -> contract.getEndDate() != null &&
                        !contract.getEndDate().isBefore(today) &&
                        !contract.getEndDate().isAfter(in30Days))
                .count();

        // Contrats expirés
        long expiredContracts = contracts.stream()
                .filter(contract -> contract.getEndDate() != null &&
                        contract.getEndDate().isBefore(today) &&
                        !contract.getStatus().equals("EXPIRE"))
                .count();

        stats.put("totalContracts", totalContracts);
        stats.put("contractsByType", contractsByType);
        stats.put("contractsByStatus", contractsByStatus);
        stats.put("contractsByDepartment", contractsByDepartment);
        stats.put("expiringSoonContracts", expiringSoonContracts);
        stats.put("expiredContracts", expiredContracts);

        return stats;
    }

    /**
     * Récupère les statistiques des utilisateurs.
     */
    public Map<String, Object> getUserStats(String role, Boolean isActive) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<User> users;
        if (role != null && isActive != null) {
            users = userRepository.findByRoleNameAndIsActive(role, isActive);
        } else if (role != null) {
            users = userRepository.findByRoleName(role);
        } else if (isActive != null) {
            if (isActive) {
                users = userRepository.findByIsActiveTrue();
            } else {
                users = userRepository.findByIsActiveFalse();
            }
        } else {
            users = userRepository.findAll();
        }

        long totalUsers = users.size();

        // Statistiques par rôle
        Map<String, Long> usersByRole = users.stream()
                .flatMap(user -> user.getRoles().stream())
                .collect(Collectors.groupingBy(
                        Role::getName,
                        Collectors.counting()
                ));

        // Statistiques par statut
        Map<String, Long> usersByStatus = users.stream()
                .collect(Collectors.groupingBy(
                        user -> user.isActive() ? "ACTIF" : "INACTIF",
                        Collectors.counting()
                ));

        // Statistiques par statut 2FA
        Map<String, Long> usersBy2FAStatus = users.stream()
                .collect(Collectors.groupingBy(
                        user -> user.is2faEnabled() ? "2FA_ACTIVÉ" : "2FA_DÉSACTIVÉ",
                        Collectors.counting()
                ));

        // Statistiques par date de création
        Map<String, Long> usersByCreationDate = users.stream()
                .collect(Collectors.groupingBy(
                        user -> user.getCreatedAt().toLocalDate().toString(),
                        Collectors.counting()
                ));

        stats.put("totalUsers", totalUsers);
        stats.put("usersByRole", usersByRole);
        stats.put("usersByStatus", usersByStatus);
        stats.put("usersBy2FAStatus", usersBy2FAStatus);
        stats.put("usersByCreationDate", usersByCreationDate);

        return stats;
    }

    /**
     * Récupère les statistiques des documents.
     */
    public Map<String, Object> getDocumentStats(String category) {
        Map<String, Object> stats = new HashMap<>();

        // Filtres
        List<Document> documents;
        if (category != null) {
            documents = documentRepository.findByCategory(category);
        } else {
            documents = documentRepository.findAll();
        }

        long totalDocuments = documents.size();

        // Statistiques par catégorie
        Map<String, Long> documentsByCategory = documents.stream()
                .collect(Collectors.groupingBy(
                        Document::getCategory,
                        Collectors.counting()
                ));

        // Statistiques par taille
        Map<String, Long> documentsBySize = documents.stream()
                .collect(Collectors.groupingBy(
                        doc -> {
                            long size = doc.getFileSize();
                            if (size < 1024) return "0-1KB";
                            else if (size < 1024 * 1024) return "1KB-1MB";
                            else if (size < 10 * 1024 * 1024) return "1MB-10MB";
                            else return "10MB+";
                        },
                        Collectors.counting()
                ));

        // Statistiques par date de création
        Map<String, Long> documentsByCreationDate = documents.stream()
                .collect(Collectors.groupingBy(
                        doc -> doc.getCreatedAt().toLocalDate().toString(),
                        Collectors.counting()
                ));

        stats.put("totalDocuments", totalDocuments);
        stats.put("documentsByCategory", documentsByCategory);
        stats.put("documentsBySize", documentsBySize);
        stats.put("documentsByCreationDate", documentsByCreationDate);

        return stats;
    }
}
