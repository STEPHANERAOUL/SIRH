package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.response.LeaveBalanceResponse;
import com.todayholding.sirh.dto.response.LeaveBalanceSummaryResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeaveBalanceService {

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private HolidayRepository holidayRepository;

    @Autowired
    private UtilityService utilityService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Récupère les soldes de congés de l'employé connecté.
     */
    public List<LeaveBalanceResponse> getLeaveBalancesByCurrentUser(String username) {
        Employee employee = employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé pour l'utilisateur " + username));
        return getLeaveBalancesByEmployee(employee.getId());
    }

    /**
     * Récupère les soldes de congés pour un employé spécifique.
     */
    public List<LeaveBalanceResponse> getLeaveBalancesByEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        List<LeaveBalance> balances = leaveBalanceRepository.findByEmployeeId(employeeId);
        List<LeavePolicy> policies = leavePolicyRepository.findAllActive();

        // Créer une carte des politiques par type
        Map<String, LeavePolicy> policyMap = policies.stream()
                .collect(Collectors.toMap(LeavePolicy::getType, policy -> policy));

        // Récupérer les soldes existants ou créer des soldes par défaut
        return policies.stream()
                .map(policy -> {
                    Optional<LeaveBalance> balanceOpt = balances.stream()
                            .filter(b -> b.getLeaveType().equals(policy.getType()))
                            .findFirst();

                    LeaveBalance balance = balanceOpt.orElseGet(() -> {
                        LeaveBalance newBalance = new LeaveBalance();
                        newBalance.setEmployeeId(employeeId);
                        newBalance.setLeaveType(policy.getType());
                        newBalance.setBalance(0.0);
                        newBalance.setYear(LocalDate.now().getYear());
                        return newBalance;
                    });

                    return mapToLeaveBalanceResponse(balance, policy, employee);
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère un résumé des soldes de congés pour l'employé connecté.
     */
    public List<LeaveBalanceSummaryResponse> getLeaveBalancesSummaryByCurrentUser(String username) {
        Employee employee = employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé pour l'utilisateur " + username));
        return getLeaveBalancesSummaryByEmployee(employee.getId());
    }

    /**
     * Récupère un résumé des soldes de congés pour un employé spécifique.
     */
    public List<LeaveBalanceSummaryResponse> getLeaveBalancesSummaryByEmployee(Long employeeId) {
        List<LeaveBalanceResponse> balances = getLeaveBalancesByEmployee(employeeId);

        // Grouper par année
        Map<Integer, List<LeaveBalanceResponse>> balancesByYear = balances.stream()
                .collect(Collectors.groupingBy(LeaveBalanceResponse::getYear));

        return balancesByYear.entrySet().stream()
                .map(entry -> {
                    int year = entry.getKey();
                    List<LeaveBalanceResponse> yearBalances = entry.getValue();

                    double totalBalance = yearBalances.stream()
                            .mapToDouble(LeaveBalanceResponse::getBalance)
                            .sum();

                    double usedBalance = yearBalances.stream()
                            .mapToDouble(LeaveBalanceResponse::getUsed)
                            .sum();

                    double remainingBalance = yearBalances.stream()
                            .mapToDouble(LeaveBalanceResponse::getRemaining)
                            .sum();

                    return LeaveBalanceSummaryResponse.builder()
                            .year(year)
                            .totalBalance(totalBalance)
                            .usedBalance(usedBalance)
                            .remainingBalance(remainingBalance)
                            .balances(yearBalances)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère les soldes de congés par département.
     */
    public List<LeaveBalanceResponse> getLeaveBalancesByDepartment(Long departmentId, int year) {
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        List<LeaveBalance> balances = leaveBalanceRepository.findByDepartmentIdAndYear(departmentId, year);

        // Créer une carte des soldes par employé et type de congé
        Map<Long, Map<String, LeaveBalance>> balanceMap = new HashMap<>();
        balances.forEach(balance -> {
            balanceMap.computeIfAbsent(balance.getEmployeeId(), k -> new HashMap<>())
                    .put(balance.getLeaveType(), balance);
        });

        // Récupérer les politiques de congés actives
        List<LeavePolicy> policies = leavePolicyRepository.findAllActive();
        Map<String, LeavePolicy> policyMap = policies.stream()
                .collect(Collectors.toMap(LeavePolicy::getType, policy -> policy));

        // Construire les réponses
        return employees.stream()
                .flatMap(employee -> policies.stream()
                        .map(policy -> {
                            LeaveBalance balance = balanceMap.getOrDefault(employee.getId(), Collections.emptyMap())
                                    .get(policy.getType());
                            return mapToLeaveBalanceResponse(
                                    balance != null ? balance : createDefaultBalance(employee.getId(), policy.getType(), year),
                                    policy,
                                    employee
                            );
                        })
                )
                .collect(Collectors.toList());
    }

    /**
     * Récupère les soldes de congés par type de congé.
     */
    public List<LeaveBalanceResponse> getLeaveBalancesByType(String type, int year) {
        List<LeaveBalance> balances = leaveBalanceRepository.findByLeaveTypeAndYear(type, year);
        LeavePolicy policy = leavePolicyRepository.findByType(type)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée pour le type: " + type));

        return balances.stream()
                .map(balance -> {
                    Employee employee = employeeRepository.findById(balance.getEmployeeId())
                            .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
                    return mapToLeaveBalanceResponse(balance, policy, employee);
                })
                .collect(Collectors.toList());
    }

    /**
     * Met à jour les soldes de congés pour tous les employés.
     */
    @Transactional
    public void updateAllLeaveBalances(int year) {
        List<Employee> employees = employeeRepository.findAll();
        List<LeavePolicy> policies = leavePolicyRepository.findAllActive();

        for (Employee employee : employees) {
            for (LeavePolicy policy : policies) {
                updateLeaveBalance(employee.getId(), policy.getType(), year);
            }
        }

        auditLogService.logAction(
                "SYSTEM",
                "UPDATE_ALL_LEAVE_BALANCES",
                "LeaveBalance",
                null,
                null,
                "Mise à jour des soldes de congés pour tous les employés pour l'année " + year,
                null
        );
    }

    /**
     * Met à jour le solde de congés pour un employé et un type de congé.
     */
    @Transactional
    public LeaveBalanceResponse updateLeaveBalance(Long employeeId, String leaveType, int year) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        LeavePolicy policy = leavePolicyRepository.findByType(leaveType)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

        // Récupérer ou créer le solde
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(employeeId, leaveType, year)
                .orElseGet(() -> {
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setEmployeeId(employeeId);
                    newBalance.setLeaveType(leaveType);
                    newBalance.setYear(year);
                    newBalance.setBalance(0.0);
                    newBalance.setUsed(0.0);
                    return newBalance;
                });

        // Calculer le solde initial (selon la politique)
        double initialBalance = calculateInitialBalance(employee, policy, year);
        balance.setInitialBalance(initialBalance);

        // Calculer le solde utilisé (à partir des demandes de congé)
        double usedBalance = calculateUsedBalance(employeeId, leaveType, year);
        balance.setUsed(usedBalance);

        // Calculer le solde restant
        double remainingBalance = initialBalance - usedBalance;
        balance.setBalance(remainingBalance);

        // Sauvegarder le solde
        LeaveBalance savedBalance = leaveBalanceRepository.save(balance);

        auditLogService.logAction(
                "SYSTEM",
                "UPDATE_LEAVE_BALANCE",
                "LeaveBalance",
                savedBalance.getId(),
                null,
                "Solde de congés mis à jour pour l'employé " + employeeId +
                        ", type: " + leaveType + ", année: " + year,
                null
        );

        return mapToLeaveBalanceResponse(savedBalance, policy, employee);
    }

    /**
     * Calcule le solde initial pour un employé et une politique de congés.
     */
    private double calculateInitialBalance(Employee employee, LeavePolicy policy, int year) {
        // Logique de calcul du solde initial (ex: basé sur l'ancienneté, le poste, etc.)
        // Exemple: 2.5 jours par mois d'ancienneté
        LocalDate hireDate = employee.getHireDate();
        int yearsOfService = LocalDate.now().getYear() - hireDate.getYear();

        // Appliquer la formule de la politique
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
        // Récupérer les demandes de congé approuvées pour l'employé, le type et l'année
        List<Leave> leaves = leaveRepository.findApprovedLeavesByEmployeeAndTypeAndYear(
                employeeId, leaveType, year
        );

        // Calculer le total des jours utilisés
        return leaves.stream()
                .mapToDouble(Leave::getDuration)
                .sum();
    }

    /**
     * Crée un solde par défaut pour un employé et un type de congé.
     */
    private LeaveBalance createDefaultBalance(Long employeeId, String leaveType, int year) {
        LeaveBalance balance = new LeaveBalance();
        balance.setEmployeeId(employeeId);
        balance.setLeaveType(leaveType);
        balance.setYear(year);
        balance.setBalance(0.0);
        balance.setUsed(0.0);
        balance.setInitialBalance(0.0);
        return balance;
    }

    /**
     * Convertit une entité LeaveBalance en LeaveBalanceResponse.
     */
    private LeaveBalanceResponse mapToLeaveBalanceResponse(LeaveBalance balance, LeavePolicy policy, Employee employee) {
        return LeaveBalanceResponse.builder()
                .id(balance.getId())
                .employeeId(balance.getEmployeeId())
                .employeeMatricule(employee.getMatricule())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .leaveType(balance.getLeaveType())
                .leaveTypeName(policy.getName())
                .year(balance.getYear())
                .initialBalance(balance.getInitialBalance())
                .used(balance.getUsed())
                .balance(balance.getBalance())
                .remaining(balance.getInitialBalance() - balance.getUsed())
                .policyId(policy.getId())
                .policyName(policy.getName())
                .policyDescription(policy.getDescription())
                .build();
    }
}
