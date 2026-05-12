package com.todayholding.sirh.service;



import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;

    public EmployeeAnalyticsResponse getEmployeeAnalytics() {
        EmployeeAnalyticsResponse response = new EmployeeAnalyticsResponse();

        // Statistiques générales
        response.setTotalEmployees(employeeRepository.count());
        response.setActiveEmployees(employeeRepository.countByStatus("ACTIF"));
        response.setInactiveEmployees(employeeRepository.countByStatus("INACTIF"));

        // Statistiques par département
        List<Department> departments = departmentRepository.findAll();
        List<DepartmentAnalyticsResponse> departmentAnalytics = departments.stream()
                .map(dept -> {
                    DepartmentAnalyticsResponse deptStats = new DepartmentAnalyticsResponse();
                    deptStats.setDepartmentId(dept.getId());
                    deptStats.setDepartmentName(dept.getName());

                    long employeeCount = employeeRepository.countByDepartmentId(dept.getId());
                    deptStats.setEmployeeCount(employeeCount);

                    long activeContracts = contractRepository.countByEmployeeDepartmentIdAndIsActiveTrue(dept.getId());
                    deptStats.setActiveContractCount(activeContracts);

                    List<Employee> deptEmployees = employeeRepository.findByDepartmentId(dept.getId());
                    double avgSalary = deptEmployees.stream()
                            .flatMap(e -> contractRepository.findByEmployeeIdAndIsActiveTrue(e.getId()).stream())
                            .mapToDouble(Contract::getSalary)
                            .average()
                            .orElse(0.0);
                    deptStats.setAverageSalary(avgSalary);

                    return deptStats;
                })
                .collect(Collectors.toList());
        response.setDepartmentAnalytics(departmentAnalytics);

        // Statistiques par poste
        Map<String, Long> positionStats = employeeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Employee::getPosition, Collectors.counting()));
        response.setPositionStats(positionStats);

        // Statistiques par statut
        Map<String, Long> statusStats = employeeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Employee::getStatus, Collectors.counting()));
        response.setStatusStats(statusStats);

        // Ancienneté moyenne
        double avgTenure = employeeRepository.findAll().stream()
                .mapToLong(e -> e.getHireDate() != null ?
                        java.time.temporal.ChronoUnit.DAYS.between(e.getHireDate(), LocalDate.now()) : 0)
                .average()
                .orElse(0.0);
        response.setAverageTenureDays((long) avgTenure);

        return response;
    }

    public ContractAnalyticsResponse getContractAnalytics() {
        ContractAnalyticsResponse response = new ContractAnalyticsResponse();

        response.setTotalContracts(contractRepository.count());
        response.setActiveContracts(contractRepository.countByIsActiveTrue());

        // Statistiques par type de contrat
        Map<ContractType, Long> typeStats = contractRepository.findAll().stream()
                .collect(Collectors.groupingBy(Contract::getType, Collectors.counting()));
        response.setTypeStats(typeStats);

        // Statistiques par statut
        Map<ContractStatus, Long> statusStats = contractRepository.findAll().stream()
                .collect(Collectors.groupingBy(Contract::getStatus, Collectors.counting()));
        response.setStatusStats(statusStats);

        // Contrats expirant bientôt
        LocalDate now = LocalDate.now();
        LocalDate in30Days = now.plusDays(30);
        List<Contract> expiringSoon = contractRepository.findByEndDateBetweenAndIsActiveTrue(now, in30Days);
        response.setExpiringSoonContracts(expiringSoon.size());

        // Salaire moyen par type de contrat
        Map<ContractType, Double> avgSalaryByType = contractRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Contract::getType,
                        Collectors.averagingDouble(Contract::getSalary)
                ));
        response.setAverageSalaryByType(avgSalaryByType);

        return response;
    }

    public LeaveAnalyticsResponse getLeaveAnalytics() {
        LeaveAnalyticsResponse response = new LeaveAnalyticsResponse();

        response.setTotalLeaves(leaveRepository.count());
        response.setPendingLeaves(leaveRepository.countByStatus(LeaveStatus.EN_ATTENTE));
        response.setApprovedLeaves(leaveRepository.countByStatus(LeaveStatus.APPROUVE));
        response.setRejectedLeaves(leaveRepository.countByStatus(LeaveStatus.REJETE));

        // Statistiques par type de congé
        Map<LeaveType, Long> typeStats = leaveRepository.findAll().stream()
                .collect(Collectors.groupingBy(Leave::getType, Collectors.counting()));
        response.setTypeStats(typeStats);

        // Statistiques par mois
        Map<YearMonth, Long> monthlyStats = leaveRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        leave -> YearMonth.from(leave.getStartDate()),
                        Collectors.counting()
                ));
        response.setMonthlyStats(monthlyStats);

        // Jours moyens de congé par type
        Map<LeaveType, Double> avgDaysByType = leaveRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Leave::getType,
                        Collectors.averagingInt(Leave::getDays)
                ));
        response.setAverageDaysByType(avgDaysByType);

        return response;
    }

    public TimeAnalyticsResponse getTimeAnalytics() {
        TimeAnalyticsResponse response = new TimeAnalyticsResponse();

        LocalDate now = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(now);
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();

        List<TimeEntry> monthlyEntries = timeEntryRepository.findByStartTimeBetween(
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
        );

        long totalSeconds = monthlyEntries.stream()
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum();
        response.setTotalHoursWorked(totalSeconds / 3600.0);
        response.setTotalTimeEntries(monthlyEntries.size());

        // Heures par employé
        Map<Long, Double> hoursByEmployee = monthlyEntries.stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getEmployee().getId(),
                        Collectors.summingLong(TimeEntry::getDurationSeconds)
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue() / 3600.0
                ));
        response.setHoursByEmployee(hoursByEmployee);

        // Heures par département
        Map<String, Double> hoursByDepartment = monthlyEntries.stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getEmployee().getDepartment() != null ?
                                entry.getEmployee().getDepartment().getName() : "Non assigné",
                        Collectors.summingLong(TimeEntry::getDurationSeconds)
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue() / 3600.0
                ));
        response.setHoursByDepartment(hoursByDepartment);

        // Heures supplémentaires
        long overtimeSeconds = monthlyEntries.stream()
                .filter(entry -> entry.getStatus() == TimeEntryStatus.HEURES_SUPPLEMENTAIRES)
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum();
        response.setOvertimeHours(overtimeSeconds / 3600.0);

        return response;
    }

    public PayrollAnalyticsResponse getPayrollAnalytics() {
        PayrollAnalyticsResponse response = new PayrollAnalyticsResponse();

        response.setTotalPayrolls(payrollRepository.count());

        double totalGross = payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getGrossSalary)
                .sum();
        response.setTotalGrossSalary(totalGross);

        double totalNet = payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum();
        response.setTotalNetSalary(totalNet);

        double totalDeductions = payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getDeductions)
                .sum();
        response.setTotalDeductions(totalDeductions);

        double totalTaxes = payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getTaxes)
                .sum();
        response.setTotalTaxes(totalTaxes);

        // Masse salariale par mois
        Map<YearMonth, Double> monthlyPayroll = payrollRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Payroll::getMonth,
                        Collectors.summingDouble(Payroll::getNetSalary)
                ));
        response.setMonthlyPayroll(monthlyPayroll);

        // Masse salariale par département
        Map<String, Double> payrollByDepartment = payrollRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        payroll -> payroll.getEmployee().getDepartment() != null ?
                                payroll.getEmployee().getDepartment().getName() : "Non assigné",
                        Collectors.summingDouble(Payroll::getNetSalary)
                ));
        response.setPayrollByDepartment(payrollByDepartment);

        return response;
    }
}