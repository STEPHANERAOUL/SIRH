package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.NotificationRequest;
import com.todayholding.sirh.dto.response.NotificationResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.NotificationRepository;
import com.todayholding.sirh.repository.NotificationTemplateRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public NotificationResponse createNotification(Notification notification) {
        notification.setCreatedAt(LocalDateTime.now());
        Notification savedNotification = notificationRepository.save(notification);
        return mapToNotificationResponse(savedNotification);
    }

    @Transactional
    public NotificationResponse createNotification(Long userId, NotificationType type, String message, String metadata) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(message);
        notification.setMetadata(metadata);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);
        return mapToNotificationResponse(savedNotification);
    }

    public List<NotificationResponse> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToNotificationResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getUnreadNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToNotificationResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);
        Notification updatedNotification = notificationRepository.save(notification);
        return mapToNotificationResponse(updatedNotification);
    }

    @Transactional
    public void markAllAsReadForUser(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdAndIsReadFalse(userId);
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    @Transactional
    public void deleteNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notificationRepository.delete(notification);
    }

    @Async
    @Transactional
    public void sendNotificationFromTemplate(String eventType, String channel, Long userId, Map<String, String> variables) {
        try {
            NotificationTemplate template = notificationTemplateRepository.findByEventTypeAndChannelAndIsActiveTrue(eventType, channel)
                    .orElseThrow(() -> new RuntimeException("No active template found for event: " + eventType + " and channel: " + channel));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Remplacer les placeholders dans le template
            String processedSubject = processTemplate(template.getSubject(), variables);
            String processedTemplate = processTemplate(template.getTemplate(), variables);

            // Envoyer la notification selon le canal
            switch (channel.toUpperCase()) {
                case "EMAIL":
                    emailService.sendEmail(user.getEmail(), processedSubject, processedTemplate);
                    break;
                case "SMS":
                    smsService.sendSms(user.getContact(), processedTemplate);
                    break;
                case "IN_APP":
                    createInAppNotification(user, template.getEventType(), processedTemplate, variables);
                    break;
                default:
                    throw new RuntimeException("Unsupported notification channel: " + channel);
            }

            // Journaliser la notification
            auditLogService.logAction(
                    "SYSTEM",
                    "SEND_NOTIFICATION",
                    "Notification",
                    null,
                    null,
                    "Notification envoyée via " + channel + " pour l'événement: " + eventType + " à l'utilisateur: " + userId,
                    null
            );
        } catch (Exception e) {
            auditLogService.logAction(
                    "SYSTEM",
                    "NOTIFICATION_ERROR",
                    "Notification",
                    null,
                    null,
                    "Erreur lors de l'envoi de la notification: " + e.getMessage(),
                    null
            );
        }
    }

    @Async
    @Transactional
    public void sendLeaveApprovalNotification(Leave leave) {
        try {
            // Trouver les approbateurs (en production, utiliser une relation manager-employé)
            List<User> approvers = userRepository.findByRoles_NameIn(Arrays.asList("DRH", "RH", "PERSONNEL_MANAGER"));

            for (User approver : approvers) {
                Map<String, String> variables = new HashMap<>();
                variables.put("approverName", approver.getFirstName() + " " + approver.getLastName());
                variables.put("employeeName", leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
                variables.put("leaveType", leave.getType().name());
                variables.put("startDate", leave.getStartDate().toString());
                variables.put("endDate", leave.getEndDate().toString());
                variables.put("days", String.valueOf(leave.getDays()));
                variables.put("reason", leave.getReason() != null ? leave.getReason() : "");
                variables.put("approvalUrl", "http://your-frontend-url/leaves/" + leave.getId() + "/approve");
                variables.put("rejectUrl", "http://your-frontend-url/leaves/" + leave.getId() + "/reject");

                sendNotificationFromTemplate("LEAVE_APPROVAL", "EMAIL", approver.getId(), variables);
                sendNotificationFromTemplate("LEAVE_APPROVAL", "IN_APP", approver.getId(), variables);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification d'approbation de congé: " + e.getMessage());
        }
    }

    @Async
    @Transactional
    public void sendLeaveStatusNotification(Leave leave, String status) {
        try {
            Map<String, String> variables = new HashMap<>();
            variables.put("employeeName", leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
            variables.put("leaveType", leave.getType().name());
            variables.put("startDate", leave.getStartDate().toString());
            variables.put("endDate", leave.getEndDate().toString());
            variables.put("days", String.valueOf(leave.getDays()));
            variables.put("status", status);
            variables.put("approvalComments", leave.getApprovalComments() != null ? leave.getApprovalComments() : "");
            variables.put("approverName", leave.getApprover() != null ?
                    leave.getApprover().getFirstName() + " " + leave.getApprover().getLastName() : "");

            sendNotificationFromTemplate("LEAVE_STATUS", "EMAIL", leave.getEmployee().getUser().getId(), variables);
            sendNotificationFromTemplate("LEAVE_STATUS", "IN_APP", leave.getEmployee().getUser().getId(), variables);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de statut de congé: " + e.getMessage());
        }
    }

    @Async
    @Transactional
    public void sendLeaveCancelledNotification(Leave leave) {
        try {
            // Trouver les approbateurs
            List<User> approvers = userRepository.findByRoles_NameIn(Arrays.asList("DRH", "RH", "PERSONNEL_MANAGER"));

            for (User approver : approvers) {
                Map<String, String> variables = new HashMap<>();
                variables.put("approverName", approver.getFirstName() + " " + approver.getLastName());
                variables.put("employeeName", leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
                variables.put("leaveType", leave.getType().name());
                variables.put("startDate", leave.getStartDate().toString());
                variables.put("endDate", leave.getEndDate().toString());
                variables.put("days", String.valueOf(leave.getDays()));
                variables.put("reason", leave.getReason() != null ? leave.getReason() : "");
                variables.put("cancelComments", leave.getApprovalComments() != null ? leave.getApprovalComments() : "");

                sendNotificationFromTemplate("LEAVE_CANCELLED", "EMAIL", approver.getId(), variables);
                sendNotificationFromTemplate("LEAVE_CANCELLED", "IN_APP", approver.getId(), variables);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification d'annulation de congé: " + e.getMessage());
        }
    }

    @Async
    @Transactional
    public void sendContractExpiryNotification(Contract contract) {
        try {
            // Trouver les destinataires (DRH et RH par défaut)
            List<User> recipients = userRepository.findByRoles_NameIn(Arrays.asList("DRH", "RH"));

            for (User recipient : recipients) {
                Map<String, String> variables = new HashMap<>();
                variables.put("recipientName", recipient.getFirstName() + " " + recipient.getLastName());
                variables.put("employeeName", contract.getEmployee().getFirstName() + " " + contract.getEmployee().getLastName());
                variables.put("employeeMatricule", contract.getEmployee().getMatricule());
                variables.put("contractNumber", contract.getContractNumber());
                variables.put("expiryDate", contract.getEndDate().toString());
                variables.put("daysUntilExpiry", String.valueOf(
                        java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), contract.getEndDate())
                ));
                variables.put("contractUrl", "http://your-frontend-url/contracts/" + contract.getId());

                sendNotificationFromTemplate("CONTRACT_EXPIRY", "EMAIL", recipient.getId(), variables);
                sendNotificationFromTemplate("CONTRACT_EXPIRY", "IN_APP", recipient.getId(), variables);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification d'expiration de contrat: " + e.getMessage());
        }
    }

    @Async
    @Transactional
    public void sendPayrollNotification(Payroll payroll) {
        try {
            Map<String, String> variables = new HashMap<>();
            variables.put("employeeName", payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
            variables.put("matricule", payroll.getEmployee().getMatricule());
            variables.put("month", payroll.getMonth().toString());
            variables.put("grossSalary", String.format("%,.2f XAF", payroll.getGrossSalary()));
            variables.put("netSalary", String.format("%,.2f XAF", payroll.getNetSalary()));
            variables.put("payrollUrl", "http://your-frontend-url/payrolls/" + payroll.getId());

            sendNotificationFromTemplate("PAYROLL_AVAILABLE", "EMAIL", payroll.getEmployee().getUser().getId(), variables);
            sendNotificationFromTemplate("PAYROLL_AVAILABLE", "IN_APP", payroll.getEmployee().getUser().getId(), variables);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de paie: " + e.getMessage());
        }
    }

    @Async
    @Transactional
    public void sendNewEmployeeNotification(Employee employee) {
        try {
            // Trouver les destinataires (DRH et RH)
            List<User> recipients = userRepository.findByRoles_NameIn(Arrays.asList("DRH", "RH"));

            for (User recipient : recipients) {
                Map<String, String> variables = new HashMap<>();
                variables.put("recipientName", recipient.getFirstName() + " " + recipient.getLastName());
                variables.put("employeeName", employee.getFirstName() + " " + employee.getLastName());
                variables.put("matricule", employee.getMatricule());
                variables.put("position", employee.getPosition());
                variables.put("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
                variables.put("hireDate", employee.getHireDate().toString());
                variables.put("employeeUrl", "http://your-frontend-url/employees/" + employee.getId());

                sendNotificationFromTemplate("NEW_EMPLOYEE", "EMAIL", recipient.getId(), variables);
                sendNotificationFromTemplate("NEW_EMPLOYEE", "IN_APP", recipient.getId(), variables);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de nouvel employé: " + e.getMessage());
        }
    }

    private void createInAppNotification(User user, NotificationType type, String message, Map<String, String> metadata) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(message);
        notification.setMetadata(metadata.toString());
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
    }

    private String processTemplate(String template, Map<String, String> variables) {
        if (template == null || template.isEmpty()) {
            return "";
        }

        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }

    NotificationResponse mapToNotificationResponse(Notification notification) {
        NotificationResponse response = modelMapper.map(notification, NotificationResponse.class);
        if (notification.getUser() != null) {
            response.setUserId(notification.getUser().getId());
            response.setUsername(notification.getUser().getUsername());
            response.setUserEmail(notification.getUser().getEmail());
        }
        return response;
    }

    public List<NotificationResponse> getUnreadNotificationsByUser(String username) {
        return this.getUnreadNotificationsByUser(username);
    }

    public void createNotification(NotificationRequest mapToNotificationRequest, String system) {
    }
}