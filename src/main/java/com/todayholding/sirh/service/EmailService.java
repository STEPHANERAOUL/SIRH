package com.todayholding.sirh.service;


import com.todayholding.sirh.model.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.from}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    @Async
    public void sendEmail(String to, String subject, String text) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(text, true);

        mailSender.send(message);
    }

    @Async
    public void sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> variables) throws MessagingException {
        Context context = new Context();
        variables.forEach(context::setVariable);

        String htmlContent = templateEngine.process(templateName, context);
        sendEmail(to, subject, htmlContent);
    }

    @Async
    public void sendWelcomeEmail(User user, String temporaryPassword) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("user", user);
        variables.put("temporaryPassword", temporaryPassword);
        variables.put("loginUrl", baseUrl + "/login");

        sendTemplateEmail(user.getEmail(), "Bienvenue sur SIRH - TODAY HOLDING", "email/welcome", variables);
    }

    @Async
    public void sendPasswordResetEmail(User user, String resetToken) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("user", user);
        variables.put("resetUrl", baseUrl + "/reset-password?token=" + resetToken);

        sendTemplateEmail(user.getEmail(), "Réinitialisation de mot de passe - SIRH", "email/password-reset", variables);
    }

    @Async
    public void send2FACode(String email, String code) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("code", code);
        variables.put("expiryMinutes", 5);

        sendTemplateEmail(email, "Votre code de vérification 2FA - SIRH", "email/2fa-code", variables);
    }

    @Async
    public void sendLeaveApprovalRequest(User approver, String employeeName, String leaveType, String dates, String approvalUrl) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("approver", approver);
        variables.put("employeeName", employeeName);
        variables.put("leaveType", leaveType);
        variables.put("dates", dates);
        variables.put("approvalUrl", approvalUrl);

        sendTemplateEmail(approver.getEmail(), "Demande d'approbation de congé - SIRH", "email/leave-approval", variables);
    }

    @Async
    public void sendContractExpiryNotification(User recipient, String contractNumber, String expiryDate, int daysUntilExpiry) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("recipient", recipient);
        variables.put("contractNumber", contractNumber);
        variables.put("expiryDate", expiryDate);
        variables.put("daysUntilExpiry", daysUntilExpiry);

        sendTemplateEmail(recipient.getEmail(), "Rappel: Expiration de contrat - SIRH", "email/contract-expiry", variables);
    }

    @Async
    public void sendPayrollNotification(User user, YearMonth month, double netSalary) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("user", user);
        variables.put("month", month.toString());
        variables.put("netSalary", netSalary);
        variables.put("payrollUrl", baseUrl + "/payrolls/" + month);

        sendTemplateEmail(user.getEmail(), "Votre bulletin de paie est disponible - SIRH", "email/payroll-notification", variables);
    }

    @Async
    public void sendNewEmployeeNotification(User hrUser, User newUser, String temporaryPassword) throws MessagingException {
        Map<String, Object> variables = new HashMap<>();
        variables.put("hrUser", hrUser);
        variables.put("newUser", newUser);
        variables.put("temporaryPassword", temporaryPassword);
        variables.put("employeeUrl", baseUrl + "/employees/" + newUser.getId());

        sendTemplateEmail(hrUser.getEmail(), "Nouvel employé ajouté au système - SIRH", "email/new-employee", variables);
    }
}