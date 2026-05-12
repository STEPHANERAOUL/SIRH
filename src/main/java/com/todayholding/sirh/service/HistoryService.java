package com.todayholding.sirh.service;

import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HistoryService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    /**
     * Récupère l'historique des contrats d'un employé.
     */
    public Page<Map<String, Object>> getEmployeeContractHistory(Long employeeId, Pageable pageable) {
        List<Contract> contracts = contractRepository.findByEmployeeIdOrderByStartDateDesc(employeeId);

        List<Map<String, Object>> history = contracts.stream()
                .map(contract -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", contract.getId());
                    map.put("type", contract.getType());
                    map.put("startDate", contract.getStartDate());
                    map.put("endDate", contract.getEndDate());
                    map.put("status", contract.getStatus());
                    map.put("salary", contract.getSalary());
                    map.put("position", contract.getPosition());
                    map.put("department", contract.getDepartment() != null ?
                            contract.getDepartment().getName() : null);
                    map.put("createdAt", contract.getCreatedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, history.size());
    }

    /**
     * Récupère l'historique des postes d'un employé.
     */
    public Page<Map<String, Object>> getEmployeePositionHistory(Long employeeId, Pageable pageable) {
        List<Contract> contracts = contractRepository.findByEmployeeIdOrderByStartDateDesc(employeeId);

        List<Map<String, Object>> history = contracts.stream()
                .map(contract -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("position", contract.getPosition());
                    map.put("department", contract.getDepartment() != null ?
                            contract.getDepartment().getName() : null);
                    map.put("startDate", contract.getStartDate());
                    map.put("endDate", contract.getEndDate());
                    map.put("salary", contract.getSalary());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, history.size());
    }

    /**
     * Récupère l'historique des salaires d'un employé.
     */
    public Page<Map<String, Object>> getEmployeeSalaryHistory(Long employeeId, Pageable pageable) {
        List<Contract> contracts = contractRepository.findByEmployeeIdOrderByStartDateDesc(employeeId);

        List<Map<String, Object>> history = contracts.stream()
                .map(contract -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("salary", contract.getSalary());
                    map.put("currency", contract.getCurrency());
                    map.put("startDate", contract.getStartDate());
                    map.put("endDate", contract.getEndDate());
                    map.put("position", contract.getPosition());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, history.size());
    }

    /**
     * Récupère l'historique des congés d'un employé.
     */
    public Page<Map<String, Object>> getEmployeeLeaveHistory(
            Long employeeId,
            String type,
            String status,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        List<Leave> leaves = leaveRepository.findByEmployeeIdAndFilters(
                employeeId, type, status, startDate, endDate, pageable
        );

        List<Map<String, Object>> history = leaves.stream()
                .map(leave -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", leave.getId());
                    map.put("type", leave.getType());
                    map.put("startDate", leave.getStartDate());
                    map.put("endDate", leave.getEndDate());
                    map.put("duration", leave.getDuration());
                    map.put("status", leave.getStatus());
                    map.put("reason", leave.getReason());
                    map.put("createdAt", leave.getCreatedAt());
                    map.put("approvedAt", leave.getApprovedAt());
                    map.put("approvedBy", leave.getApprovedBy() != null ?
                            leave.getApprovedBy().getUsername() : null);
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, leaves.getTotalElements());
    }

    /**
     * Récupère l'historique des modifications d'un employé.
     */
    public Page<Map<String, Object>> getEmployeeModificationHistory(Long employeeId, Pageable pageable) {
        List<AuditLog> auditLogs = auditLogRepository.findByEntityTypeAndEntityId(
                "Employee", employeeId, pageable
        );

        List<Map<String, Object>> history = auditLogs.stream()
                .map(log -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("action", log.getAction());
                    map.put("createdAt", log.getCreatedAt());
                    map.put("createdBy", log.getCreatedBy());
                    map.put("oldValue", log.getOldValue());
                    map.put("newValue", log.getNewValue());
                    map.put("ipAddress", log.getIpAddress());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, auditLogs.getTotalElements());
    }

    /**
     * Récupère l'historique des modifications d'un département.
     */
    public Page<Map<String, Object>> getDepartmentModificationHistory(Long departmentId, Pageable pageable) {
        List<AuditLog> auditLogs = auditLogRepository.findByEntityTypeAndEntityId(
                "Department", departmentId, pageable
        );

        List<Map<String, Object>> history = auditLogs.stream()
                .map(log -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("action", log.getAction());
                    map.put("createdAt", log.getCreatedAt());
                    map.put("createdBy", log.getCreatedBy());
                    map.put("oldValue", log.getOldValue());
                    map.put("newValue", log.getNewValue());
                    map.put("ipAddress", log.getIpAddress());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, auditLogs.getTotalElements());
    }

    /**
     * Récupère l'historique des modifications d'un contrat.
     */
    public Page<Map<String, Object>> getContractModificationHistory(Long contractId, Pageable pageable) {
        List<AuditLog> auditLogs = auditLogRepository.findByEntityTypeAndEntityId(
                "Contract", contractId, pageable
        );

        List<Map<String, Object>> history = auditLogs.stream()
                .map(log -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("action", log.getAction());
                    map.put("createdAt", log.getCreatedAt());
                    map.put("createdBy", log.getCreatedBy());
                    map.put("oldValue", log.getOldValue());
                    map.put("newValue", log.getNewValue());
                    map.put("ipAddress", log.getIpAddress());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, auditLogs.getTotalElements());
    }

    /**
     * Récupère l'historique des modifications d'une paie.
     */
    public Page<Map<String, Object>> getPayrollModificationHistory(Long payrollId, Pageable pageable) {
        List<AuditLog> auditLogs = auditLogRepository.findByEntityTypeAndEntityId(
                "Payroll", payrollId, pageable
        );

        List<Map<String, Object>> history = auditLogs.stream()
                .map(log -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("action", log.getAction());
                    map.put("createdAt", log.getCreatedAt());
                    map.put("createdBy", log.getCreatedBy());
                    map.put("oldValue", log.getOldValue());
                    map.put("newValue", log.getNewValue());
                    map.put("ipAddress", log.getIpAddress());
                    return map;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(history, pageable, auditLogs.getTotalElements());
    }
}