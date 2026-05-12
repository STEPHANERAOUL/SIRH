package com.todayholding.sirh.service;


import com.todayholding.sirh.dto.response.AuditLogResponse;
import com.todayholding.sirh.model.AuditLog;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.AuditLogRepository;
import com.todayholding.sirh.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public void logAction(String username, String action, String entityType, Long entityId,
                          String oldValue, String newValue, HttpServletRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        AuditLog auditLog = new AuditLog();
        auditLog.setUser(user);
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setCreatedAt(LocalDateTime.now());

        if (request != null) {
            auditLog.setIpAddress(request.getRemoteAddr());
        }

        auditLogRepository.save(auditLog);
    }

    public List<AuditLogResponse> getAllAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(this::mapToAuditLogResponse)
                .collect(Collectors.toList());
    }

    public Page<AuditLogResponse> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable)
                .map(this::mapToAuditLogResponse);
    }

    public List<AuditLogResponse> getAuditLogsByUserId(Long userId) {
        return auditLogRepository.findByUserId(userId).stream()
                .map(this::mapToAuditLogResponse)
                .collect(Collectors.toList());
    }

    public List<AuditLogResponse> getAuditLogsByEntityType(String entityType) {
        return auditLogRepository.findByEntityType(entityType).stream()
                .map(this::mapToAuditLogResponse)
                .collect(Collectors.toList());
    }

    public List<AuditLogResponse> getAuditLogsByAction(String action) {
        return auditLogRepository.findByAction(action).stream()
                .map(this::mapToAuditLogResponse)
                .collect(Collectors.toList());
    }

    public List<AuditLogResponse> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByCreatedAtBetween(startDate, endDate).stream()
                .map(this::mapToAuditLogResponse)
                .collect(Collectors.toList());
    }

    private AuditLogResponse mapToAuditLogResponse(AuditLog auditLog) {
        AuditLogResponse response = modelMapper.map(auditLog, AuditLogResponse.class);
        if (auditLog.getUser() != null) {
            response.setUserId(auditLog.getUser().getId());
            response.setUsername(auditLog.getUser().getUsername());
            response.setUserEmail(auditLog.getUser().getEmail());
        }
        return response;
    }
}