package com.todayholding.sirh.service;


import com.todayholding.sirh.dto.request.DashboardFilterRequest;
import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {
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
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;

    @Autowired
    private ModelMapper modelMapper;

    public DashboardResponse getAdminDashboard(DashboardFilterRequest filter) {
        DashboardResponse response = new DashboardResponse();

        // Statistiques générales
        response.setTotalEmployees(employeeRepository.count());
        response.setActiveEmployees(employeeRepository.countByStatus("ACTIF"));
        response.setInactiveEmployees(employeeRepository.countByStatus("INACTIF"));

        // Statistiques des contrats
        response.setTotalContracts(contractRepository.count());
        response.setActiveContracts(contractRepository.countByIsActiveTrue());

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        response.setExpiringContracts(contractRepository.countByEndDateBetweenAndIsActiveTrue(today, in30Days));

        // Statistiques des congés
        response.setPendingLeaves(leaveRepository.countByStatus(LeaveStatus.EN_ATTENTE));
        response.setApprovedLeaves(leaveRepository.countByStatus(LeaveStatus.APPROUVE));
        response.setRejectedLeaves(leaveRepository.countByStatus(LeaveStatus.REJETE));

        // Statistiques des pointages (pour le mois en cours)
        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();

        List<TimeEntry> timeEntries = timeEntryRepository.findByStartTimeBetween(
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
        );

        long totalHours = timeEntries.stream()
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum() / 3600; // Convertir en heures

        response.setTotalHoursWorked(totalHours);
        response.setTotalTimeEntries(timeEntries.size());

        // Statistiques de paie
        response.setTotalPayrolls(payrollRepository.count());
        response.setTotalPayrollAmount(payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum());

        // Statistiques par département
        List<Department> departments = departmentRepository.findAll();
        List<DepartmentStatsResponse> departmentStats = departments.stream()
                .map(dept -> {
                    DepartmentStatsResponse stats = new DepartmentStatsResponse();
                    stats.setDepartmentId(dept.getId());
                    stats.setDepartmentName(dept.getName());
                    stats.setEmployeeCount(employeeRepository.countByDepartmentId(dept.getId()));
                    stats.setActiveContractCount(contractRepository.countByEmployeeDepartmentIdAndIsActiveTrue(dept.getId()));
                    stats.setPendingLeavesCount(leaveRepository.countByEmployeeDepartmentIdAndStatus(dept.getId(), LeaveStatus.EN_ATTENTE));
                    return stats;
                })
                .collect(Collectors.toList());
        response.setDepartmentStats(departmentStats);

        // Employés récents
        List<Employee> recentEmployees = employeeRepository.findTop5ByOrderByHireDateDesc();
        response.setRecentEmployees(recentEmployees.stream()
                .map(this::mapToEmployeeSummaryResponse)
                .collect(Collectors.toList()));

        // Contrats récents
        List<Contract> recentContracts = contractRepository.findTop5ByOrderByStartDateDesc();
        response.setRecentContracts(recentContracts.stream()
                .map(this::mapToContractSummaryResponse)
                .collect(Collectors.toList()));

        // Demandes de congé récentes
        List<Leave> recentLeaves = leaveRepository.findTop5ByOrderByStartDateDesc();
        response.setRecentLeaves(recentLeaves.stream()
                .map(this::mapToLeaveSummaryResponse)
                .collect(Collectors.toList()));

        // Pointages récents
        List<TimeEntry> recentTimeEntries = timeEntryRepository.findTop5ByOrderByStartTimeDesc();
        response.setRecentTimeEntries(recentTimeEntries.stream()
                .map(this::mapToTimeEntrySummaryResponse)
                .collect(Collectors.toList()));

        // Bulletins de paie récents
        List<Payroll> recentPayrolls = payrollRepository.findTop5ByOrderByGeneratedAtDesc();
        response.setRecentPayrolls(recentPayrolls.stream()
                .map(this::mapToPayrollSummaryResponse)
                .collect(Collectors.toList()));

        return response;
    }

    public DashboardResponse getRhDashboard(DashboardFilterRequest filter) {
        DashboardResponse response = new DashboardResponse();

        // Statistiques des employés
        response.setTotalEmployees(employeeRepository.count());
        response.setActiveEmployees(employeeRepository.countByStatus("ACTIF"));

        // Statistiques des congés
        response.setPendingLeaves(leaveRepository.countByStatus(LeaveStatus.EN_ATTENTE));
        response.setApprovedLeaves(leaveRepository.countByStatus(LeaveStatus.APPROUVE));

        // Statistiques des pointages
        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();

        List<TimeEntry> timeEntries = timeEntryRepository.findByStartTimeBetween(
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
        );

        long totalHours = timeEntries.stream()
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum() / 3600;

        response.setTotalHoursWorked(totalHours);

        // Statistiques de paie
        response.setTotalPayrolls(payrollRepository.count());
        response.setTotalPayrollAmount(payrollRepository.findAll().stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum());

        // Demandes de congé récentes
        List<Leave> recentLeaves = leaveRepository.findTop5ByOrderByStartDateDesc();
        response.setRecentLeaves(recentLeaves.stream()
                .map(this::mapToLeaveSummaryResponse)
                .collect(Collectors.toList()));

        // Employés récents
        List<Employee> recentEmployees = employeeRepository.findTop5ByOrderByHireDateDesc();
        response.setRecentEmployees(recentEmployees.stream()
                .map(this::mapToEmployeeSummaryResponse)
                .collect(Collectors.toList()));

        return response;
    }

    public DashboardResponse getEmployeeDashboard(Long employeeId, DashboardFilterRequest filter) {
        DashboardResponse response = new DashboardResponse();

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Informations de l'employé
        EmployeeSummaryResponse employeeSummary = mapToEmployeeSummaryResponse(employee);
        response.setEmployeeSummary(employeeSummary);

        // Contrat actuel
        Contract activeContract = contractRepository.findByEmployeeIdAndIsActiveTrue(employeeId)
                .orElse(null);
        if (activeContract != null) {
            response.setActiveContract(mapToContractSummaryResponse(activeContract));
        }

        // Soldes de congés
        YearMonth currentYearMonth = YearMonth.now();
        List<LeaveBalance> leaveBalances = leaveBalanceRepository.findByEmployeeAndYear(employee, currentYearMonth.getYear());
        if (leaveBalances.isEmpty()) {
            // Initialiser les soldes si inexistants
            List<LeavePolicy> policies = leavePolicyRepository.findByIsActiveTrue();
            leaveBalances = policies.stream()
                    .map(policy -> {
                        LeaveBalance balance = new LeaveBalance();
                        balance.setEmployee(employee);
                        balance.setLeaveType(policy.getLeaveType());
                        balance.setYear(currentYearMonth.getYear());
                        balance.setAccrued(policy.getDefaultDays());
                        balance.setUsed(0);
                        balance.setCarriedOver(0);
                        balance.setBalance(policy.getDefaultDays());
                        return balance;
                    })
                    .collect(Collectors.toList());
            leaveBalanceRepository.saveAll(leaveBalances);
        }

        response.setLeaveBalances(leaveBalances.stream()
                .map(this::mapToLeaveBalanceSummaryResponse)
                .collect(Collectors.toList()));

        // Pointages récents
        List<TimeEntry> recentTimeEntries = timeEntryRepository.findTop5ByEmployeeIdOrderByStartTimeDesc(employeeId);
        response.setRecentTimeEntries(recentTimeEntries.stream()
                .map(this::mapToTimeEntrySummaryResponse)
                .collect(Collectors.toList()));

        // Bulletins de paie récents
        List<Payroll> recentPayrolls = payrollRepository.findTop5ByEmployeeIdOrderByGeneratedAtDesc(employeeId);
        response.setRecentPayrolls(recentPayrolls.stream()
                .map(this::mapToPayrollSummaryResponse)
                .collect(Collectors.toList()));

        // Demandes de congé récentes
        List<Leave> recentLeaves = leaveRepository.findTop5ByEmployeeIdOrderByStartDateDesc(employeeId);
        response.setRecentLeaves(recentLeaves.stream()
                .map(this::mapToLeaveSummaryResponse)
                .collect(Collectors.toList()));

        // Statistiques des pointages pour le mois en cours
        LocalDate startOfMonth = currentYearMonth.atDay(1);
        LocalDate endOfMonth = currentYearMonth.atEndOfMonth();
        List<TimeEntry> monthlyTimeEntries = timeEntryRepository.findByEmployeeIdAndStartTimeBetween(
                employeeId,
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
        );
        long monthlyHours = monthlyTimeEntries.stream()
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum() / 3600;
        response.setTotalHoursWorked(monthlyHours);
        response.setTotalTimeEntries(monthlyTimeEntries.size());

        return response;
    }

    public ManagerDashboardResponse getManagerDashboard(Long managerId, DashboardFilterRequest filter) {
        ManagerDashboardResponse response = new ManagerDashboardResponse();

        // Récupérer les employés sous la responsabilité du manager
        // (En production, il faudrait une relation manager-employé dans la base)
        // Pour cet exemple, nous allons supposer que le manager a accès à tous les employés
        List<Employee> teamEmployees = employeeRepository.findAll();

        response.setTeamSize(teamEmployees.size());

        // Statistiques de l'équipe
        long activeTeamMembers = teamEmployees.stream()
                .filter(e -> "ACTIF".equals(e.getStatus()))
                .count();
        response.setActiveTeamMembers(activeTeamMembers);

        // Congés de l'équipe
        List<Leave> teamLeaves = leaveRepository.findByEmployeeIn(teamEmployees);
        response.setTeamPendingLeaves((int) teamLeaves.stream()
                .filter(l -> l.getStatus() == LeaveStatus.EN_ATTENTE)
                .count());
        response.setTeamApprovedLeaves((int) teamLeaves.stream()
                .filter(l -> l.getStatus() == LeaveStatus.APPROUVE)
                .count());

        // Pointages de l'équipe
        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();

        List<TimeEntry> teamTimeEntries = timeEntryRepository.findByEmployeeInAndStartTimeBetween(
                teamEmployees,
                startOfMonth.atStartOfDay(),
                endOfMonth.atTime(23, 59, 59)
        );

        long totalTeamHours = teamTimeEntries.stream()
                .mapToLong(TimeEntry::getDurationSeconds)
                .sum() / 3600;
        response.setTotalTeamHoursWorked(totalTeamHours);

        // Employés de l'équipe
        response.setTeamEmployees(teamEmployees.stream()
                .map(this::mapToEmployeeSummaryResponse)
                .collect(Collectors.toList()));

        // Demandes de congé en attente de l'équipe
        response.setTeamPendingLeaves(teamLeaves.stream()
                .filter(l -> l.getStatus() == LeaveStatus.EN_ATTENTE)
                .map(this::mapToLeaveSummaryResponse)
                .collect(Collectors.toList()));

        return response;
    }

    private EmployeeSummaryResponse mapToEmployeeSummaryResponse(Employee employee) {
        EmployeeSummaryResponse response = new EmployeeSummaryResponse();
        response.setId(employee.getId());
        response.setMatricule(employee.getMatricule());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setPosition(employee.getPosition());
        response.setDepartment(employee.getDepartment() != null ? employee.getDepartment().getName() : null);
        response.setDepartmentName(employee.getDepartment() != null ? employee.getDepartment().getName() : null);
        response.setHireDate(employee.getHireDate());
        response.setStatus(employee.getStatus());
        if (employee.getUser() != null) {
            response.setEmail(employee.getUser().getEmail());
            response.setPhone(employee.getContact());
        }
        return response;
    }

    private ContractSummaryResponse mapToContractSummaryResponse(Contract contract) {
        ContractSummaryResponse response = new ContractSummaryResponse();
        response.setId(contract.getId());
        response.setContractNumber(contract.getContractNumber());
        response.setType(contract.getType());
        response.setStartDate(contract.getStartDate());
        response.setEndDate(contract.getEndDate());
        response.setSalary(contract.getSalary());
        response.setStatus(contract.getStatus());
        response.setIsActive(contract.isActive());
        return response;
    }

    private LeaveBalanceSummaryResponse mapToLeaveBalanceSummaryResponse(LeaveBalance leaveBalance) {
        LeaveBalanceSummaryResponse response = new LeaveBalanceSummaryResponse();
        response.setLeaveType(leaveBalance.getLeaveType());
        response.setBalance(leaveBalance.getBalance());
        response.setAccrued(leaveBalance.getAccrued());
        response.setUsed(leaveBalance.getUsed());
        response.setCarriedOver(leaveBalance.getCarriedOver());
        response.setYear(leaveBalance.getYear());
        response.setAvailable(leaveBalance.getBalance() - leaveBalance.getUsed());
        return response;
    }

    private TimeEntrySummaryResponse mapToTimeEntrySummaryResponse(TimeEntry timeEntry) {
        TimeEntrySummaryResponse response = new TimeEntrySummaryResponse();
        response.setId(timeEntry.getId());
        response.setStartTime(timeEntry.getStartTime());
        response.setEndTime(timeEntry.getEndTime());
        response.setDurationSeconds(timeEntry.getDurationSeconds());
        response.setSite(timeEntry.getSite());
        response.setActivity(timeEntry.getActivity());
        response.setStatus(timeEntry.getStatus());
        if (timeEntry.getEmployee() != null) {
            response.setEmployeeId(timeEntry.getEmployee().getId());
            response.setEmployeeMatricule(timeEntry.getEmployee().getMatricule());
            response.setEmployeeName(timeEntry.getEmployee().getFirstName() + " " + timeEntry.getEmployee().getLastName());
        }
        response.setLatitude(timeEntry.getLatitude());
        response.setLongitude(timeEntry.getLongitude());
        return response;
    }

    private PayrollSummaryResponse mapToPayrollSummaryResponse(Payroll payroll) {
        PayrollSummaryResponse response = new PayrollSummaryResponse();
        response.setId(payroll.getId());
        response.setMonth(payroll.getMonth());
        response.setGrossSalary(payroll.getGrossSalary());
        response.setNetSalary(payroll.getNetSalary());
        response.setDeductions(payroll.getDeductions());
        response.setTaxes(payroll.getTaxes());
        response.setGeneratedAt(payroll.getGeneratedAt());
        response.setPaymentMethod(payroll.getPaymentMethod());
        response.setBankTransferStatus(payroll.getBankTransferStatus());
        if (payroll.getEmployee() != null) {
            response.setEmployeeId(payroll.getEmployee().getId());
            response.setEmployeeMatricule(payroll.getEmployee().getMatricule());
            response.setEmployeeName(payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
        }
        return response;
    }

    private LeaveSummaryResponse mapToLeaveSummaryResponse(Leave leave) {
        LeaveSummaryResponse response = new LeaveSummaryResponse();
        response.setId(leave.getId());
        response.setType(leave.getType());
        response.setStartDate(leave.getStartDate());
        response.setEndDate(leave.getEndDate());
        response.setDays(leave.getDays());
        response.setStatus(leave.getStatus());
        response.setReason(leave.getReason());
        if (leave.getEmployee() != null) {
            response.setEmployeeId(leave.getEmployee().getId());
            response.setEmployeeMatricule(leave.getEmployee().getMatricule());
            response.setEmployeeName(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
        }
        if (leave.getApprover() != null) {
            response.setApproverId(leave.getApprover().getId());
            response.setApproverName(leave.getApprover().getUsername());
        }
        response.setApprovalDate(leave.getApprovalDate());
        return response;
    }
}