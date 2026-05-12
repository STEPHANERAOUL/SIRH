package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.NotificationTemplateRequest;
import com.todayholding.sirh.dto.response.NotificationTemplateResponse;
import com.todayholding.sirh.model.NotificationTemplate;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.LeavePolicyRepository;
import com.todayholding.sirh.repository.NotificationTemplateRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des templates de notification.
 * Permet de créer, mettre à jour, supprimer et rechercher des templates,
 * ainsi que de les utiliser pour envoyer des notifications personnalisées.
 */
@Service
public class NotificationTemplateService {

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private PushNotificationService pushNotificationService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Crée un nouveau template de notification.
     * @param templateRequest Requête contenant les détails du template.
     * @return Réponse avec les détails du template créé.
     */
    @Transactional
    public NotificationTemplateResponse createNotificationTemplate(NotificationTemplateRequest templateRequest) {
        // Vérifier si un template avec le même nom et type d'événement existe déjà
        boolean exists = notificationTemplateRepository.existsByNameAndEventType(
                templateRequest.getName(),
                templateRequest.getEventType()
        );
        if (exists) {
            throw new RuntimeException("Un template avec le même nom et type d'événement existe déjà");
        }

        NotificationTemplate template = NotificationTemplate.builder()
                .name(templateRequest.getName())
                .description(templateRequest.getDescription())
                .eventType(templateRequest.getEventType()) // Ex: "LEAVE_REQUEST", "CONTRACT_EXPIRY"
                .channel(templateRequest.getChannel()) // Ex: "EMAIL", "SMS", "IN_APP", "PUSH"
                .subject(templateRequest.getSubject())
                .body(templateRequest.getBody())
                .isActive(templateRequest.isActive())
                .isDefault(templateRequest.isDefault())
                .variables(templateRequest.getVariables()) // Ex: ["employeeName", "leaveType", "startDate"]
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        NotificationTemplate savedTemplate = notificationTemplateRepository.save(template);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_NOTIFICATION_TEMPLATE",
                "NotificationTemplate",
                savedTemplate.getId(),
                null,
                "Template de notification créé: " + savedTemplate.getName() +
                        " (type: " + savedTemplate.getEventType() + ", canal: " + savedTemplate.getChannel() + ")",
                null
        );

        return mapToNotificationTemplateResponse(savedTemplate);
    }

    /**
     * Récupère tous les templates de notification avec pagination.
     * @param eventType Filtre par type d'événement (optionnel).
     * @param channel Filtre par canal (optionnel).
     * @param pageable Paramètres de pagination.
     * @return Page de templates de notification.
     */
    public Page<NotificationTemplateResponse> getAllNotificationTemplates(
            String eventType, String channel, Pageable pageable) {
        Page<NotificationTemplate> templates;
        if (eventType != null && channel != null) {
            templates = notificationTemplateRepository.findByEventTypeAndChannel(eventType, channel, pageable);
        } else if (eventType != null) {
            templates = notificationTemplateRepository.findByEventType(eventType, pageable);
        } else if (channel != null) {
            templates = notificationTemplateRepository.findByChannel(channel, pageable);
        } else {
            templates = notificationTemplateRepository.findAll(pageable);
        }
        return templates.map(this::mapToNotificationTemplateResponse);
    }

    /**
     * Récupère un template de notification par son ID.
     * @param id ID du template.
     * @return Réponse avec les détails du template.
     */
    public Optional<NotificationTemplateResponse> getNotificationTemplateById(Long id) {
        return notificationTemplateRepository.findById(id)
                .map(this::mapToNotificationTemplateResponse);
    }

    /**
     * Récupère un template de notification par type d'événement et canal.
     * @param eventType Type d'événement (ex: "LEAVE_REQUEST").
     * @param channel Canal (ex: "EMAIL").
     * @return Réponse avec les détails du template.
     */
    public Optional<NotificationTemplateResponse> getNotificationTemplateByEventTypeAndChannel(
            String eventType, String channel) {
        return notificationTemplateRepository.findByEventTypeAndChannel(eventType, channel)
                .map(this::mapToNotificationTemplateResponse);
    }

    /**
     * Met à jour un template de notification.
     * @param id ID du template à mettre à jour.
     * @param templateRequest Requête contenant les nouveaux détails du template.
     * @return Réponse avec les détails du template mis à jour.
     */
    @Transactional
    public NotificationTemplateResponse updateNotificationTemplate(
            Long id, NotificationTemplateRequest templateRequest) {
        NotificationTemplate template = notificationTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template de notification non trouvé"));

        template.setName(templateRequest.getName());
        template.setDescription(templateRequest.getDescription());
        template.setEventType(templateRequest.getEventType());
        template.setChannel(templateRequest.getChannel());
        template.setSubject(templateRequest.getSubject());
        template.setBody(templateRequest.getBody());
        template.setIsActive(templateRequest.isActive());
        template.setIsDefault(templateRequest.isDefault());
        template.setVariables(templateRequest.getVariables());
        template.setUpdatedAt(LocalDateTime.now());
        template.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        NotificationTemplate updatedTemplate = notificationTemplateRepository.save(template);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_NOTIFICATION_TEMPLATE",
                "NotificationTemplate",
                updatedTemplate.getId(),
                null,
                "Template de notification mis à jour: " + updatedTemplate.getName(),
                null
        );

        return mapToNotificationTemplateResponse(updatedTemplate);
    }

    /**
     * Supprime un template de notification.
     * @param id ID du template à supprimer.
     */
    @Transactional
    public void deleteNotificationTemplate(Long id) {
        NotificationTemplate template = notificationTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template de notification non trouvé"));

        notificationTemplateRepository.delete(template);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_NOTIFICATION_TEMPLATE",
                "NotificationTemplate",
                id,
                null,
                "Template de notification supprimé: " + template.getName(),
                null
        );
    }

    /**
     * Active un template de notification.
     * @param id ID du template à activer.
     * @return Réponse avec les détails du template activé.
     */
    @Transactional
    public NotificationTemplateResponse activateNotificationTemplate(Long id) {
        NotificationTemplate template = notificationTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template de notification non trouvé"));

        template.setActive(true);
        template.setUpdatedAt(LocalDateTime.now());
        template.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        NotificationTemplate updatedTemplate = notificationTemplateRepository.save(template);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "ACTIVATE_NOTIFICATION_TEMPLATE",
                "NotificationTemplate",
                updatedTemplate.getId(),
                null,
                "Template de notification activé: " + updatedTemplate.getName(),
                null
        );

        return mapToNotificationTemplateResponse(updatedTemplate);
    }

    /**
     * Désactive un template de notification.
     * @param id ID du template à désactiver.
     * @return Réponse avec les détails du template désactivé.
     */
    @Transactional
    public NotificationTemplateResponse deactivateNotificationTemplate(Long id) {
        NotificationTemplate template = notificationTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template de notification non trouvé"));

        template.setActive(false);
        template.setUpdatedAt(LocalDateTime.now());
        template.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        NotificationTemplate updatedTemplate = notificationTemplateRepository.save(template);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DEACTIVATE_NOTIFICATION_TEMPLATE",
                "NotificationTemplate",
                updatedTemplate.getId(),
                null,
                "Template de notification désactivé: " + updatedTemplate.getName(),
                null
        );

        return mapToNotificationTemplateResponse(updatedTemplate);
    }

    /**
     * Récupère les templates de notification actifs.
     * @return Liste des templates actifs.
     */
    public List<NotificationTemplateResponse> getActiveNotificationTemplates() {
        return notificationTemplateRepository.findByIsActiveTrue().stream()
                .map(this::mapToNotificationTemplateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les templates de notification par défaut.
     * @return Liste des templates par défaut.
     */
    public List<NotificationTemplateResponse> getDefaultNotificationTemplates() {
        return notificationTemplateRepository.findByIsDefaultTrue().stream()
                .map(this::mapToNotificationTemplateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Recherche des templates de notification par nom ou type d'événement.
     * @param query Requête de recherche.
     * @param pageable Paramètres de pagination.
     * @return Page de templates correspondant à la recherche.
     */
    public Page<NotificationTemplateResponse> searchNotificationTemplates(String query, Pageable pageable) {
        return notificationTemplateRepository.searchByNameOrEventType(query, pageable)
                .map(this::mapToNotificationTemplateResponse);
    }

    /**
     * Récupère les types d'événements disponibles pour les templates.
     * @return Liste des types d'événements.
     */
    public List<String> getEventTypes() {
        return notificationTemplateRepository.findDistinctEventTypes();
    }

    /**
     * Récupère les canaux disponibles pour les notifications.
     * @return Liste des canaux.
     */
    public List<String> getChannels() {
        return Arrays.asList("EMAIL", "SMS", "IN_APP", "PUSH");
    }

    /**
     * Envoie une notification en utilisant un template.
     * @param templateId ID du template à utiliser.
     * @param recipientId ID du destinataire (utilisateur ou employé).
     * @param variables Variables à remplacer dans le template (ex: {"employeeName": "Jean Dupont"}).
     * @param metadata Métadonnées supplémentaires (optionnel).
     * @return Réponse avec les détails de la notification envoyée.
     */
    @Transactional
    public Map<String, Object> sendNotificationFromTemplate(
            Long templateId,
            Long recipientId,
            Map<String, String> variables,
            Map<String, Object> metadata) {

        NotificationTemplate template = notificationTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template de notification non trouvé"));

        if (!template.isActive()) {
            throw new RuntimeException("Le template de notification est désactivé");
        }

        // Remplacer les variables dans le sujet et le corps
        String subject = replaceVariables(template.getSubject(), variables);
        String body = replaceVariables(template.getBody(), variables);

        Map<String, Object> result = new HashMap<>();
        result.put("templateId", templateId);
        result.put("recipientId", recipientId);
        result.put("eventType", template.getEventType());
        result.put("channel", template.getChannel());
        result.put("subject", subject);
        result.put("body", body);
        result.put("timestamp", LocalDateTime.now());

        // Envoyer la notification selon le canal
        switch (template.getChannel()) {
            case "EMAIL":
                result.putAll(sendEmailNotification(template, recipientId, subject, body, variables, metadata));
                break;
            case "SMS":
                result.putAll(sendSmsNotification(template, recipientId, body, variables, metadata));
                break;
            case "IN_APP":
                result.putAll(sendInAppNotification(template, recipientId, subject, body, variables, metadata));
                break;
            case "PUSH":
                result.putAll(sendPushNotification(template, recipientId, subject, body, variables, metadata));
                break;
            default:
                throw new RuntimeException("Canal de notification non supporté: " + template.getChannel());
        }

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "SEND_NOTIFICATION_FROM_TEMPLATE",
                "NotificationTemplate",
                templateId,
                null,
                "Notification envoyée via le template " + template.getName() +
                        " (canal: " + template.getChannel() + ", destinataire: " + recipientId + ")",
                null
        );

        return result;
    }

    /**
     * Envoie une notification par email en utilisant un template.
     */
    private Map<String, Object> sendEmailNotification(
            NotificationTemplate template,
            Long recipientId,
            String subject,
            String body,
            Map<String, String> variables,
            Map<String, Object> metadata) {

        // Récupérer l'email du destinataire (via UserRepository ou EmployeeRepository)
        String recipientEmail = getRecipientEmail(recipientId);
        if (recipientEmail == null) {
            throw new RuntimeException("Aucun email trouvé pour le destinataire " + recipientId);
        }

        // Envoyer l'email
        Map<String, Object> emailVariables = new HashMap<>(variables);
        emailVariables.put("templateName", template.getName());
        emailVariables.put("eventType", template.getEventType());

        boolean emailSent = emailService.sendTemplateEmail(
                recipientEmail,
                subject,
                "email/" + template.getEventType().toLowerCase(), // Chemin vers le template Thymeleaf
                emailVariables
        );

        Map<String, Object> result = new HashMap<>();
        result.put("success", emailSent);
        result.put("channel", "EMAIL");
        result.put("recipientEmail", recipientEmail);
        result.put("sentAt", LocalDateTime.now());

        if (!emailSent) {
            result.put("error", "Échec de l'envoi de l'email");
        }

        return result;
    }

    /**
     * Envoie une notification par SMS en utilisant un template.
     */
    private Map<String, Object> sendSmsNotification(
            NotificationTemplate template,
            Long recipientId,
            String body,
            Map<String, String> variables,
            Map<String, Object> metadata) {

        // Récupérer le numéro de téléphone du destinataire
        String recipientPhone = getRecipientPhone(recipientId);
        if (recipientPhone == null) {
            throw new RuntimeException("Aucun numéro de téléphone trouvé pour le destinataire " + recipientId);
        }

        // Envoyer le SMS
        boolean smsSent = smsService.sendSms(recipientPhone, body);

        Map<String, Object> result = new HashMap<>();
        result.put("success", smsSent);
        result.put("channel", "SMS");
        result.put("recipientPhone", recipientPhone);
        result.put("sentAt", LocalDateTime.now());

        if (!smsSent) {
            result.put("error", "Échec de l'envoi du SMS");
        }

        return result;
    }

    /**
     * Envoie une notification in-app en utilisant un template.
     */
    private Map<String, Object> sendInAppNotification(
            NotificationTemplate template,
            Long recipientId,
            String subject,
            String body,
            Map<String, String> variables,
            Map<String, Object> metadata) {

        // Créer une notification in-app
        com.todayholding.sirh.model.Notification notification = com.todayholding.sirh.model.Notification.builder()
                .title(subject)
                .message(body)
                .type(template.getEventType())
                .entityType(metadata != null ? (String) metadata.get("entityType") : null)
                .entityId(metadata != null ? (Long) metadata.get("entityId") : null)
                .recipientId(recipientId)
                .priority("MEDIUM")
                .metadata(metadata)
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        notificationService.createNotification(
                mapToNotificationRequest(notification),
                SecurityUtils.getCurrentUsername().orElse("SYSTEM")
        );

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("channel", "IN_APP");
        result.put("recipientId", recipientId);
        result.put("sentAt", LocalDateTime.now());

        return result;
    }

    /**
     * Envoie une notification push en utilisant un template.
     */
    private Map<String, Object> sendPushNotification(
            NotificationTemplate template,
            Long recipientId,
            String subject,
            String body,
            Map<String, String> variables,
            Map<String, Object> metadata) {

        // Créer une requête de notification push
        com.todayholding.sirh.dto.request.PushNotificationRequest pushRequest =
                com.todayholding.sirh.dto.request.PushNotificationRequest.builder()
                        .title(subject)
                        .message(body)
                        .userId(recipientId)
                        .data(metadata)
                        .build();

        Map<String, Object> result = pushNotificationService.sendPushNotificationToUser(pushRequest);
        result.put("channel", "PUSH");

        return result;
    }

    /**
     * Remplace les variables dans un texte par leurs valeurs.
     * @param text Texte contenant des variables (ex: "Bonjour {employeeName}").
     * @param variables Map des variables et leurs valeurs (ex: {"employeeName": "Jean Dupont"}).
     * @return Texte avec les variables remplacées.
     */
    private String replaceVariables(String text, Map<String, String> variables) {
        if (text == null || variables == null) {
            return text;
        }

        String result = text;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            result = result.replace(placeholder, entry.getValue());
        }
        return result;
    }

    /**
     * Récupère l'email d'un destinataire (utilisateur ou employé).
     */
    private String getRecipientEmail(Long recipientId) {
        // Implémentation à adapter selon votre modèle de données
        // Exemple : Récupérer l'email depuis UserRepository ou EmployeeRepository
        return userRepository.findById(recipientId)
                .map(com.todayholding.sirh.model.User::getEmail)
                .orElse(null);
    }

    /**
     * Récupère le numéro de téléphone d'un destinataire.
     */
    private String getRecipientPhone(Long recipientId) {
        // Implémentation à adapter selon votre modèle de données
        // Exemple : Récupérer le téléphone depuis EmployeeRepository
        return employeeRepository.findById(recipientId)
                .map(com.todayholding.sirh.model.Employee::getContact)
                .orElse(null);
    }

    /**
     * Convertit une entité NotificationTemplate en NotificationTemplateResponse.
     */
    private NotificationTemplateResponse mapToNotificationTemplateResponse(NotificationTemplate template) {
        return NotificationTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .description(template.getDescription())
                .eventType(template.getEventType())
                .channel(template.getChannel())
                .subject(template.getSubject())
                .body(template.getBody())
                .isActive(template.isActive())
                .isDefault(template.isDefault())
                .variables(template.getVariables())
                .createdAt(template.getCreatedAt())
                .createdBy(template.getCreatedBy())
                .updatedAt(template.getUpdatedAt())
                .updatedBy(template.getUpdatedBy())
                .build();
    }

    /**
     * Convertit une entité Notification en NotificationRequest.
     */
    private com.todayholding.sirh.dto.request.NotificationRequest mapToNotificationRequest(
            com.todayholding.sirh.model.Notification notification) {
        return com.todayholding.sirh.dto.request.NotificationRequest.builder()
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .entityType(notification.getEntityType())
                .entityId(notification.getEntityId())
                .recipientId(notification.getRecipientId())
                .priority(notification.getPriority())
                .actionUrl(notification.getActionUrl())
                .metadata(notification.getMetadata())
                .build();
    }

    // ====================== Repositories et Services Injectés ======================
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeavePolicyRepository leavePolicyRepository;
}