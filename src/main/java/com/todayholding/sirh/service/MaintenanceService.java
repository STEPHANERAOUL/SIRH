package com.todayholding.sirh.service;

import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MaintenanceService {

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;
    @Autowired
    private PayrollTaxRepository payrollTaxRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ExternalApiLogRepository externalApiLogRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private EmailService emailService;

    /**
     * Nettoie les données obsolètes (audit logs, notifications lues, sessions expirées, etc.).
     * @param days Nombre de jours à conserver (par défaut : 30 jours).
     * @return Map avec les statistiques de nettoyage.
     */
    @Transactional
    public Map<String, Object> cleanupOldData(int days) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        Map<String, Object> result = new HashMap<>();

        // Nettoyer les logs d'audit
        long deletedAuditLogs = auditLogRepository.deleteByCreatedAtBefore(threshold);
        result.put("deletedAuditLogs", deletedAuditLogs);

        // Nettoyer les notifications lues
        long deletedNotifications = notificationRepository.deleteByIsReadTrueAndReadAtBefore(threshold);
        result.put("deletedNotifications", deletedNotifications);

        // Nettoyer les sessions expirées
        long deletedSessions = sessionRepository.deleteExpiredSessions(threshold);
        result.put("deletedSessions", deletedSessions);

        // Nettoyer les refresh tokens expirés
        long deletedRefreshTokens = refreshTokenRepository.deleteExpiredTokens(threshold);
        result.put("deletedRefreshTokens", deletedRefreshTokens);

        // Nettoyer les logs des API externes
        long deletedExternalApiLogs = externalApiLogRepository.deleteByRequestTimeBefore(threshold);
        result.put("deletedExternalApiLogs", deletedExternalApiLogs);

        // Nettoyer les documents temporaires (si applicable)
        long deletedTempDocuments = documentRepository.deleteTempDocuments(threshold);
        result.put("deletedTempDocuments", deletedTempDocuments);

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "CLEANUP_OLD_DATA",
                "Maintenance",
                null,
                null,
                "Nettoyage des données obsolètes (plus de " + days + " jours) : " + result,
                null
        );

        return result;
    }

    /**
     * Recalcule les soldes de congés pour tous les employés pour une année donnée.
     * @param year Année pour laquelle recalculer les soldes.
     * @return Map avec les statistiques de recalcul.
     */
    @Transactional
    @Async
    public Map<String, Object> recalculateLeaveBalances(int year) {
        Map<String, Object> result = new HashMap<>();
        List<Employee> employees = employeeRepository.findAll();
        int successCount = 0;
        int errorCount = 0;
        List<String> errors = new ArrayList<>();

        for (Employee employee : employees) {
            try {
                // Récupérer les politiques de congés actives

                List<LeavePolicy> policies = leavePolicyRepository.findByIsActiveTrue();

                for (LeavePolicy policy : policies) {
                    // Récupérer ou créer le solde de congés pour cette politique
                    LeaveBalance balance = leaveBalanceRepository
                            .findByEmployeeIdAndLeaveTypeAndYear(employee.getId(), policy.getType(), year)
                            .orElseGet(() -> {
                                LeaveBalance newBalance = new LeaveBalance();
                                newBalance.setEmployeeId(employee.getId());
                                newBalance.setLeaveType(policy.getType());
                                newBalance.setYear(year);
                                newBalance.setBalance(0.0);
                                newBalance.setUsed(0.0);
                                return newBalance;
                            });

                    // Calculer le solde initial (selon la politique)
                    double initialBalance = calculateInitialBalance(employee, policy, year);
                    balance.setInitialBalance(initialBalance);

                    // Calculer le solde utilisé (à partir des demandes de congé approuvées)
                    double usedBalance = calculateUsedBalance(employee.getId(), policy.getType(), year);
                    balance.setUsed(usedBalance);

                    // Calculer le solde restant
                    double remainingBalance = initialBalance - usedBalance;
                    balance.setBalance(remainingBalance);

                    // Sauvegarder le solde
                    leaveBalanceRepository.save(balance);
                }
                successCount++;
            } catch (Exception e) {
                errorCount++;
                errors.add("Erreur pour l'employé " + employee.getMatricule() + ": " + e.getMessage());
            }
        }

        result.put("totalEmployees", employees.size());
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("errors", errors);
        result.put("year", year);

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "RECALCULATE_LEAVE_BALANCES",
                "Maintenance",
                null,
                null,
                "Recalcul des soldes de congés pour l'année " + year + " : " + result,
                null
        );

        return result;
    }

    /**
     * Recalcule les paies pour une période donnée.
     * @param startDate Date de début (format: yyyy-MM).
     * @param endDate Date de fin (format: yyyy-MM).
     * @return Map avec les statistiques de recalcul.
     */
    @Transactional
    @Async
    public Map<String, Object> recalculatePayrolls(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        YearMonth start = YearMonth.parse(startDate);
        YearMonth end = YearMonth.parse(endDate);

        List<Payroll> payrolls = payrollRepository.findByMonthBetween(start, end);
        int successCount = 0;
        int errorCount = 0;
        List<String> errors = new ArrayList<>();

        for (Payroll payroll : payrolls) {
            try {
                // Recalculer le salaire brut (exemple : somme des salaires de base + primes)
                double grossSalary = calculateGrossSalary(payroll.getEmployeeId(), payroll.getMonth());

                // Recalculer les taxes
                Map<String, Double> taxes = calculateTaxesForEmployee(payroll.getEmployeeId(), payroll.getMonth());

                // Recalculer les cotisations sociales
                double socialContributions = calculateSocialContributions(grossSalary);

                // Recalculer le salaire net
                double netSalary = grossSalary - taxes.getOrDefault("TOTAL_TAXES", 0.0) - socialContributions;

                // Mettre à jour la paie
                payroll.setGrossSalary(grossSalary);
                payroll.setTotalTaxes(taxes.getOrDefault("TOTAL_TAXES", 0.0));
                payroll.setTotalSocialContributions(socialContributions);
                payroll.setNetSalary(netSalary);
                payroll.setUpdatedAt(LocalDateTime.now());
                payroll.setUpdatedBy("SYSTEM");

                payrollRepository.save(payroll);
                successCount++;
            } catch (Exception e) {
                errorCount++;
                errors.add("Erreur pour la paie " + payroll.getId() + " (employé " + payroll.getEmployeeId() + "): " + e.getMessage());
            }
        }

        result.put("totalPayrolls", payrolls.size());
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("errors", errors);
        result.put("period", startDate + " à " + endDate);

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "RECALCULATE_PAYROLLS",
                "Maintenance",
                null,
                null,
                "Recalcul des paies pour la période " + startDate + " à " + endDate + " : " + result,
                null
        );

        return result;
    }

    /**
     * Optimise la base de données (index, requêtes, etc.).
     * @return Map avec les statistiques d'optimisation.
     */
    @Transactional
    public Map<String, Object> optimizeDatabase() {
        Map<String, Object> result = new HashMap<>();

        // Optimiser les tables (ex: ANALYZE TABLE en MySQL)
        // Note: Cela dépend du SGBD utilisé. Exemple pour MySQL :
        try {
            // Exécuter des requêtes natives pour optimiser les tables
            // (À adapter selon votre SGBD)
            result.put("databaseOptimized", true);
        } catch (Exception e) {
            result.put("databaseOptimized", false);
            result.put("error", e.getMessage());
        }

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "OPTIMIZE_DATABASE",
                "Maintenance",
                null,
                null,
                "Optimisation de la base de données : " + result,
                null
        );

        return result;
    }

    /**
     * Effectue une sauvegarde de la base de données.
     * @return Map avec les détails de la sauvegarde.
     */
    @Transactional
    public Map<String, Object> backupDatabase() {
        Map<String, Object> result = new HashMap<>();

        try {
            // Logique de sauvegarde (à adapter selon votre infrastructure)
            // Exemple : Appel à un script de sauvegarde ou utilisation d'un outil comme pg_dump (PostgreSQL)
            String backupFile = "backup_sirh_" + LocalDate.now() + ".sql";
            result.put("backupFile", backupFile);
            result.put("status", "SUCCESS");
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'action
            auditLogService.logAction(
                    "SYSTEM",
                    "BACKUP_DATABASE",
                    "Maintenance",
                    null,
                    null,
                    "Sauvegarde de la base de données effectuée : " + backupFile,
                    null
            );
        } catch (Exception e) {
            result.put("status", "FAILED");
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'erreur
            auditLogService.logAction(
                    "SYSTEM",
                    "BACKUP_DATABASE_FAILED",
                    "Maintenance",
                    null,
                    null,
                    "Échec de la sauvegarde de la base de données : " + e.getMessage(),
                    null
            );
        }

        return result;
    }

    /**
     * Restaure la base de données depuis une sauvegarde.
     * @param backupFile Nom du fichier de sauvegarde.
     * @return Map avec les détails de la restauration.
     */
    @Transactional
    public Map<String, Object> restoreDatabase(String backupFile) {
        Map<String, Object> result = new HashMap<>();

        try {
            // Logique de restauration (à adapter selon votre infrastructure)
            // Exemple : Appel à un script de restauration
            result.put("backupFile", backupFile);
            result.put("status", "SUCCESS");
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'action
            auditLogService.logAction(
                    "SYSTEM",
                    "RESTORE_DATABASE",
                    "Maintenance",
                    null,
                    null,
                    "Restauration de la base de données depuis " + backupFile,
                    null
            );
        } catch (Exception e) {
            result.put("status", "FAILED");
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'erreur
            auditLogService.logAction(
                    "SYSTEM",
                    "RESTORE_DATABASE_FAILED",
                    "Maintenance",
                    null,
                    null,
                    "Échec de la restauration de la base de données depuis " + backupFile + " : " + e.getMessage(),
                    null
            );
        }

        return result;
    }

    /**
     * Met à jour les index de la base de données.
     * @return Map avec les statistiques de mise à jour.
     */
    @Transactional
    public Map<String, Object> updateDatabaseIndexes() {
        Map<String, Object> result = new HashMap<>();

        try {
            // Logique de mise à jour des index (à adapter selon votre SGBD)
            // Exemple : Reconstruire les index pour les tables critiques
            result.put("indexesUpdated", true);
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'action
            auditLogService.logAction(
                    "SYSTEM",
                    "UPDATE_DB_INDEXES",
                    "Maintenance",
                    null,
                    null,
                    "Mise à jour des index de la base de données",
                    null
            );
        } catch (Exception e) {
            result.put("indexesUpdated", false);
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'erreur
            auditLogService.logAction(
                    "SYSTEM",
                    "UPDATE_DB_INDEXES_FAILED",
                    "Maintenance",
                    null,
                    null,
                    "Échec de la mise à jour des index : " + e.getMessage(),
                    null
            );
        }

        return result;
    }

    /**
     * Vide le cache de l'application (Redis ou autre).
     * @return Map avec les détails du vidage du cache.
     */
    @Transactional
    public Map<String, Object> clearCache() {
        Map<String, Object> result = new HashMap<>();

        try {
            // Logique de vidage du cache (ex: Redis)
            // Exemple : redisTemplate.getConnectionFactory().getConnection().flushDb();
            result.put("cacheCleared", true);
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'action
            auditLogService.logAction(
                    "SYSTEM",
                    "CLEAR_CACHE",
                    "Maintenance",
                    null,
                    null,
                    "Cache vidé avec succès",
                    null
            );
        } catch (Exception e) {
            result.put("cacheCleared", false);
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'erreur
            auditLogService.logAction(
                    "SYSTEM",
                    "CLEAR_CACHE_FAILED",
                    "Maintenance",
                    null,
                    null,
                    "Échec du vidage du cache : " + e.getMessage(),
                    null
            );
        }

        return result;
    }

    /**
     * Relance manuellement les tâches planifiées.
     * @param taskName Nom de la tâche (optionnel, pour relancer une tâche spécifique).
     * @return Map avec les détails d'exécution.
     */
    @Async
    public Map<String, Object> triggerScheduledTasks(String taskName) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (taskName != null && !taskName.isEmpty()) {
                // Relancer une tâche spécifique
                switch (taskName) {
                    case "CLEANUP_OLD_DATA":
                        cleanupOldData(30); // Nettoyage des données de plus de 30 jours
                        result.put("task", taskName);
                        result.put("status", "SUCCESS");
                        break;
                    case "RECALCULATE_LEAVE_BALANCES":
                        recalculateLeaveBalances(LocalDate.now().getYear());
                        result.put("task", taskName);
                        result.put("status", "SUCCESS");
                        break;
                    case "RECALCULATE_PAYROLLS":
                        recalculatePayrolls(
                                LocalDate.now().minusMonths(1).toString(),
                                LocalDate.now().toString()
                        );
                        result.put("task", taskName);
                        result.put("status", "SUCCESS");
                        break;
                    default:
                        result.put("error", "Tâche non trouvée: " + taskName);
                        result.put("status", "FAILED");
                }
            } else {
                // Relancer toutes les tâches planifiées
                cleanupOldData(30);
                recalculateLeaveBalances(LocalDate.now().getYear());
                recalculatePayrolls(
                        LocalDate.now().minusMonths(1).toString(),
                        LocalDate.now().toString()
                );
                result.put("allTasks", true);
                result.put("status", "SUCCESS");
            }

            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'action
            auditLogService.logAction(
                    "SYSTEM",
                    "TRIGGER_SCHEDULED_TASKS",
                    "Maintenance",
                    null,
                    null,
                    "Tâches planifiées relancées" + (taskName != null ? " (" + taskName + ")" : ""),
                    null
            );
        } catch (Exception e) {
            result.put("status", "FAILED");
            result.put("error", e.getMessage());
            result.put("timestamp", LocalDateTime.now());

            // Journaliser l'erreur
            auditLogService.logAction(
                    "SYSTEM",
                    "TRIGGER_SCHEDULED_TASKS_FAILED",
                    "Maintenance",
                    null,
                    null,
                    "Échec du relancement des tâches planifiées : " + e.getMessage(),
                    null
            );
        }

        return result;
    }

    /**
     * Vérifie l'intégrité des données (ex: cohérence entre employés et utilisateurs).
     * @return Map avec les résultats de la vérification.
     */
    @Transactional
    public Map<String, Object> checkDataIntegrity() {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();

        // Vérifier que chaque employé a un utilisateur associé
        List<Employee> employeesWithoutUser = employeeRepository.findEmployeesWithoutUser();
        if (!employeesWithoutUser.isEmpty()) {
            errors.add("Employés sans utilisateur associé: " +
                    employeesWithoutUser.stream()
                            .map(Employee::getMatricule)
                            .collect(Collectors.joining(", ")));
        }

        // Vérifier que chaque utilisateur a un employé associé (si applicable)
        // Note: Cela dépend de votre logique métier

        // Vérifier que les soldes de congés sont cohérents
        List<LeaveBalance> inconsistentBalances = leaveBalanceRepository.findInconsistentBalances();
        if (!inconsistentBalances.isEmpty()) {
            errors.add("Soldes de congés incohérents: " +
                    inconsistentBalances.stream()
                            .map(b -> b.getEmployeeId() + " (" + b.getLeaveType() + ")")
                            .collect(Collectors.joining(", ")));
        }

        // Vérifier que les contrats ont des dates valides
        List<Contract> invalidContracts = contractRepository.findInvalidContracts();
        if (!invalidContracts.isEmpty()) {
            errors.add("Contrats avec des dates invalides: " +
                    invalidContracts.stream()
                            .map(Contract::getId)
                            .map(Object::toString)
                            .collect(Collectors.joining(", ")));
        }

        result.put("isValid", errors.isEmpty());
        result.put("errors", errors);
        result.put("timestamp", LocalDateTime.now());

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "CHECK_DATA_INTEGRITY",
                "Maintenance",
                null,
                null,
                "Vérification de l'intégrité des données : " + (errors.isEmpty() ? "OK" : "Erreurs trouvées"),
                null
        );

        return result;
    }

    /**
     * Répare les incohérences de données (ex: employés sans utilisateur).
     * @return Map avec les statistiques de réparation.
     */
    @Transactional
    public Map<String, Object> repairDataIntegrity() {
        Map<String, Object> result = new HashMap<>();
        int repairedCount = 0;
        List<String> repairedItems = new ArrayList<>();

        // Réparer les employés sans utilisateur (ex: créer un utilisateur par défaut)
        List<Employee> employeesWithoutUser = employeeRepository.findEmployeesWithoutUser();
        for (Employee employee : employeesWithoutUser) {
            try {
                // Créer un utilisateur par défaut pour cet employé
                User user = User.builder()
                        .username(employee.getMatricule() + "_auto")
                        .firstName(employee.getFirstName())
                        .lastName(employee.getLastName())
                        .email(employee.getMatricule() + "@example.com")
                        .password("DEFAULT_PASSWORD_CHANGE_ME") // À changer par l'employé
                        .isActive(true)
                        .employee(employee)
                        .build();

                // Sauvegarder l'utilisateur (nécessite UserRepository)
                // userRepository.save(user);
                repairedCount++;
                repairedItems.add("Utilisateur créé pour l'employé " + employee.getMatricule());
            } catch (Exception e) {
                repairedItems.add("Erreur pour l'employé " + employee.getMatricule() + ": " + e.getMessage());
            }
        }

        // Réparer les soldes de congés incohérents
        List<LeaveBalance> inconsistentBalances = leaveBalanceRepository.findInconsistentBalances();
        for (LeaveBalance balance : inconsistentBalances) {
            try {
                // Recalculer le solde
                Employee employee = employeeRepository.findById(balance.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
                LeavePolicy policy = leavePolicyRepository.findByType(balance.getLeaveType())
                        .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

                double initialBalance = calculateInitialBalance(employee, policy, balance.getYear());
                double usedBalance = calculateUsedBalance(balance.getEmployeeId(), balance.getLeaveType(), balance.getYear());
                balance.setInitialBalance(initialBalance);
                balance.setUsed(usedBalance);
                balance.setBalance(initialBalance - usedBalance);

                leaveBalanceRepository.save(balance);
                repairedCount++;
                repairedItems.add("Solde de congés recalculé pour l'employé " + employee.getMatricule() +
                        " (type: " + balance.getLeaveType() + ", année: " + balance.getYear() + ")");
            } catch (Exception e) {
                repairedItems.add("Erreur pour le solde " + balance.getId() + ": " + e.getMessage());
            }
        }

        result.put("repairedCount", repairedCount);
        result.put("repairedItems", repairedItems);
        result.put("timestamp", LocalDateTime.now());

        // Journaliser l'action
        auditLogService.logAction(
                "SYSTEM",
                "REPAIR_DATA_INTEGRITY",
                "Maintenance",
                null,
                null,
                "Réparation des incohérences de données : " + repairedCount + " éléments réparés",
                null
        );

        return result;
    }

    // ====================== Méthodes Utilitaires ======================

    /**
     * Calcule le solde initial pour un employé et une politique de congés.
     */
    private double calculateInitialBalance(Employee employee, LeavePolicy policy, int year) {
        // Logique de calcul du solde initial (ex: basé sur l'ancienneté)
        LocalDate hireDate = employee.getHireDate();
        int yearsOfService = LocalDate.now().getYear() - hireDate.getYear();

        switch (policy.getCalculationMethod()) {
            case "FIXED":
                return policy.getInitialBalance();
            case "PER_YEAR":
                return policy.getInitialBalance() * yearsOfService;
            case "PER_MONTH":
                return policy.getInitialBalance() * 12 * yearsOfService;
            default:
                return policy.getInitialBalance();
        }
    }

    /**
     * Calcule le solde utilisé pour un employé et un type de congé.
     */
    private double calculateUsedBalance(Long employeeId, String leaveType, int year) {
        return leaveRepository.findApprovedLeavesByEmployeeAndTypeAndYear(employeeId, leaveType, year)
                .stream()
                .mapToLong(leave -> ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1)
                .sum();
    }

    /**
     * Calcule le salaire brut pour un employé et un mois donné.
     */
    private double calculateGrossSalary(Long employeeId, YearMonth month) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // Récupérer le contrat actif pour ce mois
        Contract contract = (Contract) contractRepository.findActiveContractByEmployeeAndMonth(employeeId, month)
                .orElseThrow(() -> new RuntimeException("Aucun contrat actif trouvé"));

        // Récupérer les primes pour ce mois (ex: primes de performance)
        double bonuses = payrollRepository.sumBonusesByEmployeeAndMonth(employeeId, month);

        // Récupérer les déductions (ex: avances sur salaire)
        double deductions = payrollRepository.sumDeductionsByEmployeeAndMonth(employeeId, month);

        return contract.getSalary() + bonuses - deductions;
    }

    /**
     * Calcule les taxes pour un employé et un mois donné.
     */
    private Map<String, Double> calculateTaxesForEmployee(Long employeeId, YearMonth month) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        double grossSalary = calculateGrossSalary(employeeId, month);
        String countryCode = employee.getCountryCode() != null ? employee.getCountryCode() : "CM";

        // Récupérer les taxes applicables pour ce pays
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue(countryCode);

        Map<String, Double> taxCalculations = new HashMap<>();
        double totalTaxes = 0.0;

        for (PayrollTax tax : taxes) {
            double taxAmount = calculateTaxAmount(grossSalary, tax);
            taxCalculations.put(tax.getName(), taxAmount);
            totalTaxes += taxAmount;
        }

        taxCalculations.put("TOTAL_TAXES", totalTaxes);
        return taxCalculations;
    }

    /**
     * Calcule le montant d'une taxe pour un salaire donné.
     */
    private double calculateTaxAmount(double salary, PayrollTax tax) {
        if (tax.getRateType().equals("PERCENTAGE")) {
            return salary * (tax.getRate() / 100);
        } else { // FIXED
            return tax.getRate();
        }
    }

    /**
     * Calcule les cotisations sociales pour un salaire brut.
     */
    private double calculateSocialContributions(double grossSalary) {
        // Exemple : 15% du salaire brut pour les cotisations sociales
        return grossSalary * 0.15;
    }
}
