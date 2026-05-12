package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.LeavePolicyRequest;
import com.todayholding.sirh.dto.response.LeavePolicyResponse;
import com.todayholding.sirh.model.LeavePolicy;
import com.todayholding.sirh.repository.LeavePolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeavePolicyService {

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Crée une nouvelle politique de congés.
     */
    @Transactional
    public LeavePolicyResponse createLeavePolicy(LeavePolicyRequest leavePolicyRequest) {
        LeavePolicy leavePolicy = LeavePolicy.builder()
                .name(leavePolicyRequest.getName())
                .type(leavePolicyRequest.getType())
                .description(leavePolicyRequest.getDescription())
                .initialBalance(leavePolicyRequest.getInitialBalance())
                .maxBalance(leavePolicyRequest.getMaxBalance())
                .minBalance(leavePolicyRequest.getMinBalance())
                .accrualRate(leavePolicyRequest.getAccrualRate())
                .accrualPeriod(leavePolicyRequest.getAccrualPeriod())
                .calculationMethod(leavePolicyRequest.getCalculationMethod())
                .isPaid(leavePolicyRequest.isPaid())
                .requiresApproval(leavePolicyRequest.isRequiresApproval())
                .requiresAttachments(leavePolicyRequest.isRequiresAttachments())
                .maxDuration(leavePolicyRequest.getMaxDuration())
                .minDuration(leavePolicyRequest.getMinDuration())
                .noticePeriod(leavePolicyRequest.getNoticePeriod())
                .isActive(leavePolicyRequest.isActive())
                .applicableToAll(leavePolicyRequest.isApplicableToAll())
                .countryCode(leavePolicyRequest.getCountryCode())
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        LeavePolicy savedLeavePolicy = leavePolicyRepository.save(leavePolicy);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_LEAVE_POLICY",
                "LeavePolicy",
                savedLeavePolicy.getId(),
                null,
                "Politique de congés créée: " + savedLeavePolicy.getName(),
                null
        );

        return mapToLeavePolicyResponse(savedLeavePolicy);
    }

    /**
     * Récupère toutes les politiques de congés avec pagination.
     */
    public Page<LeavePolicyResponse> getAllLeavePolicies(Pageable pageable) {
        return leavePolicyRepository.findAll(pageable)
                .map(this::mapToLeavePolicyResponse);
    }

    /**
     * Récupère une politique de congés par son ID.
     */
    public LeavePolicyResponse getLeavePolicyById(Long id) {
        LeavePolicy leavePolicy = leavePolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));
        return mapToLeavePolicyResponse(leavePolicy);
    }

    /**
     * Récupère une politique de congés par type.
     */
    public LeavePolicyResponse getLeavePolicyByType(String type) {
        LeavePolicy leavePolicy = leavePolicyRepository.findByType(type)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée pour le type: " + type));
        return mapToLeavePolicyResponse(leavePolicy);
    }

    /**
     * Met à jour une politique de congés.
     */
    @Transactional
    public LeavePolicyResponse updateLeavePolicy(Long id, LeavePolicyRequest leavePolicyRequest) {
        LeavePolicy leavePolicy = leavePolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

        leavePolicy.setName(leavePolicyRequest.getName());
        leavePolicy.setType(leavePolicyRequest.getType());
        leavePolicy.setDescription(leavePolicyRequest.getDescription());
        leavePolicy.setInitialBalance(leavePolicyRequest.getInitialBalance());
        leavePolicy.setMaxBalance(leavePolicyRequest.getMaxBalance());
        leavePolicy.setMinBalance(leavePolicyRequest.getMinBalance());
        leavePolicy.setAccrualRate(leavePolicyRequest.getAccrualRate());
        leavePolicy.setAccrualPeriod(leavePolicyRequest.getAccrualPeriod());
        leavePolicy.setCalculationMethod(leavePolicyRequest.getCalculationMethod());
        leavePolicy.setPaid(leavePolicyRequest.isPaid());
        leavePolicy.setRequiresApproval(leavePolicyRequest.isRequiresApproval());
        leavePolicy.setRequiresAttachments(leavePolicyRequest.isRequiresAttachments());
        leavePolicy.setMaxDuration(leavePolicyRequest.getMaxDuration());
        leavePolicy.setMinDuration(leavePolicyRequest.getMinDuration());
        leavePolicy.setNoticePeriod(leavePolicyRequest.getNoticePeriod());
        leavePolicy.setActive(leavePolicyRequest.isActive());
        leavePolicy.setApplicableToAll(leavePolicyRequest.isApplicableToAll());
        leavePolicy.setCountryCode(leavePolicyRequest.getCountryCode());
        leavePolicy.setUpdatedAt(LocalDateTime.now());
        leavePolicy.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        LeavePolicy updatedLeavePolicy = leavePolicyRepository.save(leavePolicy);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_LEAVE_POLICY",
                "LeavePolicy",
                updatedLeavePolicy.getId(),
                null,
                "Politique de congés mise à jour: " + updatedLeavePolicy.getName(),
                null
        );

        return mapToLeavePolicyResponse(updatedLeavePolicy);
    }

    /**
     * Supprime une politique de congés.
     */
    @Transactional
    public void deleteLeavePolicy(Long id) {
        LeavePolicy leavePolicy = leavePolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

        leavePolicyRepository.delete(leavePolicy);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_LEAVE_POLICY",
                "LeavePolicy",
                id,
                null,
                "Politique de congés supprimée: " + leavePolicy.getName(),
                null
        );
    }

    /**
     * Active une politique de congés.
     */
    @Transactional
    public LeavePolicyResponse activateLeavePolicy(Long id) {
        LeavePolicy leavePolicy = leavePolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

        leavePolicy.setActive(true);
        leavePolicy.setUpdatedAt(LocalDateTime.now());
        leavePolicy.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        LeavePolicy updatedLeavePolicy = leavePolicyRepository.save(leavePolicy);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "ACTIVATE_LEAVE_POLICY",
                "LeavePolicy",
                updatedLeavePolicy.getId(),
                null,
                "Politique de congés activée: " + updatedLeavePolicy.getName(),
                null
        );

        return mapToLeavePolicyResponse(updatedLeavePolicy);
    }

    /**
     * Désactive une politique de congés.
     */
    @Transactional
    public LeavePolicyResponse deactivateLeavePolicy(Long id) {
        LeavePolicy leavePolicy = leavePolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Politique de congés non trouvée"));

        leavePolicy.setActive(false);
        leavePolicy.setUpdatedAt(LocalDateTime.now());
        leavePolicy.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        LeavePolicy updatedLeavePolicy = leavePolicyRepository.save(leavePolicy);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DEACTIVATE_LEAVE_POLICY",
                "LeavePolicy",
                updatedLeavePolicy.getId(),
                null,
                "Politique de congés désactivée: " + updatedLeavePolicy.getName(),
                null
        );

        return mapToLeavePolicyResponse(updatedLeavePolicy);
    }

    /**
     * Récupère les politiques de congés actives.
     */
    public List<LeavePolicyResponse> getActiveLeavePolicies() {
        return leavePolicyRepository.findByIsActiveTrue().stream()
                .map(this::mapToLeavePolicyResponse)
                .collect(Collectors.toList());
    }

    /**
     * Recherche des politiques de congés.
     */
    public Page<LeavePolicyResponse> searchLeavePolicies(String query, Pageable pageable) {
        return leavePolicyRepository.searchByNameOrDescription(query, pageable)
                .map(this::mapToLeavePolicyResponse);
    }

    /**
     * Récupère les types de politiques de congés.
     */
    public List<String> getLeavePolicyTypes() {
        return leavePolicyRepository.findDistinctTypes();
    }

    /**
     * Convertit une entité LeavePolicy en LeavePolicyResponse.
     */
    private LeavePolicyResponse mapToLeavePolicyResponse(LeavePolicy leavePolicy) {
        return LeavePolicyResponse.builder()
                .id(leavePolicy.getId())
                .name(leavePolicy.getName())
                .type(leavePolicy.getType())
                .description(leavePolicy.getDescription())
                .initialBalance(leavePolicy.getInitialBalance())
                .maxBalance(leavePolicy.getMaxBalance())
                .minBalance(leavePolicy.getMinBalance())
                .accrualRate(leavePolicy.getAccrualRate())
                .accrualPeriod(leavePolicy.getAccrualPeriod())
                .calculationMethod(leavePolicy.getCalculationMethod())
                .isPaid(leavePolicy.isPaid())
                .requiresApproval(leavePolicy.isRequiresApproval())
                .requiresAttachments(leavePolicy.isRequiresAttachments())
                .maxDuration(leavePolicy.getMaxDuration())
                .minDuration(leavePolicy.getMinDuration())
                .noticePeriod(leavePolicy.getNoticePeriod())
                .isActive(leavePolicy.isActive())
                .applicableToAll(leavePolicy.isApplicableToAll())
                .countryCode(leavePolicy.getCountryCode())
                .createdAt(leavePolicy.getCreatedAt())
                .createdBy(leavePolicy.getCreatedBy())
                .updatedAt(leavePolicy.getUpdatedAt())
                .updatedBy(leavePolicy.getUpdatedBy())
                .build();
    }
}
