package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.LeaveRequest;
import com.todayholding.sirh.dto.response.LeaveResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import com.todayholding.sirh.security.CustomUserDetails;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LeaveService {
    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LeaveAttachmentRepository leaveAttachmentRepository;

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private WorkflowService workflowService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public LeaveResponse createLeave(LeaveRequest leaveRequest, List<MultipartFile> attachments) throws IOException {
        Employee employee = employeeRepository.findById(leaveRequest.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        User requester = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Requester not found"));

        // Vérifier si l'employé a suffisamment de jours de congé
        LeavePolicy policy = leavePolicyRepository.findByLeaveTypeAndIsActiveTrue(leaveRequest.getType())
                .orElseThrow(() -> new RuntimeException("Leave policy not found for type: " + leaveRequest.getType()));

        LeaveBalance balance = leaveBalanceRepository.findByEmployeeAndLeaveTypeAndYear(employee, leaveRequest.getType(), LocalDate.now().getYear())
                .orElseGet(() -> {
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setEmployee(employee);
                    newBalance.setLeaveType(leaveRequest.getType());
                    newBalance.setYear(LocalDate.now().getYear());
                    newBalance.setAccrued(policy.getDefaultDays());
                    newBalance.setUsed(0);
                    newBalance.setCarriedOver(0);
                    newBalance.setBalance(policy.getDefaultDays());
                    return leaveBalanceRepository.save(newBalance);
                });

        long requestedDays = ChronoUnit.DAYS.between(leaveRequest.getStartDate(), leaveRequest.getEndDate()) + 1;
        if (requestedDays > balance.getBalance()) {
            throw new RuntimeException("Insufficient leave balance. Available: " + balance.getBalance() + " days, Requested: " + requestedDays + " days");
        }

        Leave leave = modelMapper.map(leaveRequest, Leave.class);
        leave.setEmployee(employee);
        leave.setDays((int) requestedDays);
        leave.setStatus(LeaveStatus.EN_ATTENTE);
        leave.setRequester(requester);

        Leave savedLeave = leaveRepository.save(leave);

        // Traiter les pièces jointes
        if (attachments != null && !attachments.isEmpty()) {
            List<LeaveAttachment> leaveAttachments = new ArrayList<>();
            for (MultipartFile file : attachments) {
                try {
                    com.todayholding.sirh.dto.request.DocumentRequest docRequest = new com.todayholding.sirh.dto.request.DocumentRequest();
                    docRequest.setCategory("LEAVE_ATTACHMENT");
                    docRequest.setDescription("Pièce jointe à la demande de congé #" + savedLeave.getId());
                    docRequest.setFile(file);
                    docRequest.setEmployeeId(employee.getId());
                    docRequest.setUserId(requester.getId());

                    com.todayholding.sirh.dto.response.DocumentResponse docResponse = documentService.uploadDocument(
                            docRequest, file, requester.getUsername());

                    LeaveAttachment attachment = new LeaveAttachment();
                    attachment.setLeave(savedLeave);
                    attachment.setName(docResponse.getName());
                    attachment.setOriginalFileName(docResponse.getOriginalFileName());
                    attachment.setType(docResponse.getType());
                    attachment.setFileSize(docResponse.getFileSize());
                    attachment.setFilePath(docResponse.getFilePath());
                    attachment.setFileUrl(docResponse.getFileUrl());
                    attachment.setStorageType(docResponse.getStorageType());
                    attachment.setUploadedAt(LocalDate.now().atStartOfDay());
                    attachment.setUploadedBy(requester.getUsername());
                    attachment.setIsRequired(policy.isRequiresDocument());

                    leaveAttachments.add(attachment);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors du téléchargement de la pièce jointe: " + e.getMessage());
                }
            }
            leaveAttachmentRepository.saveAll(leaveAttachments);
            savedLeave.setAttachments(leaveAttachments);
        }

        // Démarrer le workflow
        workflowService.startWorkflow("LEAVE", savedLeave.getId(), requester.getId());

        // Envoyer une notification aux approbateurs
        notificationService.sendLeaveApprovalNotification(savedLeave);

        return mapToLeaveResponse(savedLeave);
    }

    public List<LeaveResponse> getAllLeaves() {
        return leaveRepository.findAll().stream()
                .map(this::mapToLeaveResponse)
                .collect(Collectors.toList());
    }

    public Optional<LeaveResponse> getLeaveById(Long id) {
        return leaveRepository.findById(id)
                .map(this::mapToLeaveResponse);
    }

    public List<LeaveResponse> getLeavesByEmployeeId(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToLeaveResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getLeavesByStatus(LeaveStatus status) {
        return leaveRepository.findByStatus(status).stream()
                .map(this::mapToLeaveResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getPendingLeavesForApprover(Long approverId) {
        // En production, il faudrait une relation entre les approbateurs et les demandes
        // Pour cet exemple, nous retournons toutes les demandes en attente
        return leaveRepository.findByStatus(LeaveStatus.EN_ATTENTE).stream()
                .map(this::mapToLeaveResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public LeaveResponse approveLeave(Long id, Long approverId, String comments) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        leave.setStatus(LeaveStatus.APPROUVE);
        leave.setApprover(approver);
        leave.setApprovalDate(LocalDate.now());
        leave.setApprovalComments(comments);

        Leave updatedLeave = leaveRepository.save(leave);

        // Mettre à jour le solde de congé
        updateLeaveBalance(leave);

        // Passer à l'étape suivante du workflow
        workflowService.executeWorkflowStep("LEAVE", leave.getId(), "APPROVE", approverId);

        // Envoyer une notification à l'employé
        notificationService.sendLeaveStatusNotification(leave, "APPROUVÉ");

        return mapToLeaveResponse(updatedLeave);
    }

    @Transactional
    public LeaveResponse rejectLeave(Long id, Long approverId, String comments) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        leave.setStatus(LeaveStatus.REJETE);
        leave.setApprover(approver);
        leave.setApprovalDate(LocalDate.now());
        leave.setApprovalComments(comments);

        Leave updatedLeave = leaveRepository.save(leave);

        // Passer à l'étape suivante du workflow
        workflowService.executeWorkflowStep("LEAVE", leave.getId(), "REJECT", approverId);

        // Envoyer une notification à l'employé
        notificationService.sendLeaveStatusNotification(leave, "REJETÉ");

        return mapToLeaveResponse(updatedLeave);
    }

    @Transactional
    public void cancelLeave(Long id, String comments) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        if (leave.getStatus() != LeaveStatus.EN_ATTENTE) {
            throw new RuntimeException("Cannot cancel a leave that is not pending");
        }

        leave.setStatus(LeaveStatus.REJETE);
        leave.setApprovalComments("Annulé par l'employé: " + comments);
        leave.setApprovalDate(LocalDate.now());

        leaveRepository.save(leave);

        // Envoyer une notification aux approbateurs
        notificationService.sendLeaveCancelledNotification(leave);
    }

    @Transactional
    public void updateLeaveBalance(Leave leave) {
        LeavePolicy policy = leavePolicyRepository.findByLeaveTypeAndIsActiveTrue(leave.getType())
                .orElseThrow(() -> new RuntimeException("Leave policy not found"));

        LeaveBalance balance = leaveBalanceRepository.findByEmployeeAndLeaveTypeAndYear(
                        leave.getEmployee(), leave.getType(), leave.getStartDate().getYear())
                .orElseGet(() -> {
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setEmployee(leave.getEmployee());
                    newBalance.setLeaveType(leave.getType());
                    newBalance.setYear(leave.getStartDate().getYear());
                    newBalance.setAccrued(policy.getDefaultDays());
                    newBalance.setUsed(0);
                    newBalance.setCarriedOver(0);
                    newBalance.setBalance(policy.getDefaultDays());
                    return leaveBalanceRepository.save(newBalance);
                });

        if (leave.getStatus() == LeaveStatus.APPROUVE) {
            balance.setUsed(balance.getUsed() + leave.getDays());
            balance.setBalance(balance.getAccrued() + balance.getCarriedOver() - balance.getUsed());
        } else if (leave.getStatus() == LeaveStatus.REJETE) {
            // Si le congé était précédemment approuvé, réduire les jours utilisés
            if (balance.getUsed() >= leave.getDays()) {
                balance.setUsed(balance.getUsed() - leave.getDays());
                balance.setBalance(balance.getAccrued() + balance.getCarriedOver() - balance.getUsed());
            }
        }

        leaveBalanceRepository.save(balance);
    }

    private Long getCurrentUserId() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userDetails.getId();
    }

    private LeaveResponse mapToLeaveResponse(Leave leave) {
        LeaveResponse response = modelMapper.map(leave, LeaveResponse.class);
        if (leave.getEmployee() != null) {
            response.setEmployeeId(leave.getEmployee().getId());
            response.setEmployeeMatricule(leave.getEmployee().getMatricule());
            response.setEmployeeName(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
        }
        if (leave.getApprover() != null) {
            response.setApproverId(leave.getApprover().getId());
            response.setApproverName(leave.getApprover().getUsername());
        }
        if (leave.getRequester() != null) {
            response.setRequesterId(leave.getRequester().getId());
            response.setRequesterName(leave.getRequester().getUsername());
        }
        if (leave.getAttachments() != null && !leave.getAttachments().isEmpty()) {
            response.setAttachmentCount(leave.getAttachments().size());
            response.setHasAttachments(true);
        }
        return response;
    }
}