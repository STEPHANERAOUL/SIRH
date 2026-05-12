package com.todayholding.sirh.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Map;

@Service
public class SmsService {

    @Value("${sms.api.url:https://api.smsprovider.com/send}")
    private String smsApiUrl;

    @Value("${sms.api.key:}")
    private String smsApiKey;

    @Value("${sms.sender.id:TodayHolding}")
    private String smsSenderId;

    private final RestTemplate restTemplate;

    public SmsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Envoie un SMS à un numéro de téléphone.
     */
    public boolean sendSms(String phoneNumber, String message) {
        try {
            // Construire la requête
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + smsApiKey);

            // Corps de la requête (adapté selon le fournisseur SMS)
            Map<String, String> requestBody = Map.of(
                    "sender", smsSenderId,
                    "recipient", phoneNumber,
                    "message", message
            );

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

            // Envoyer la requête
            ResponseEntity<Map> response = restTemplate.postForEntity(smsApiUrl, requestEntity, Map.class);

            // Vérifier la réponse
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                return responseBody != null && (boolean) responseBody.getOrDefault("success", false);
            }
            return false;
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi du SMS: " + e.getMessage());
            return false;
        }
    }

    /**
     * Envoie un SMS avec un code de vérification (pour 2FA).
     */
    public boolean sendVerificationCode(String phoneNumber, String code) {
        String message = "Votre code de vérification pour SIRH est: " + code +
                ". Ce code expire dans 5 minutes. Ne le partagez avec personne.";
        return sendSms(phoneNumber, message);
    }

    /**
     * Envoie un SMS de notification.
     */
    public boolean sendNotificationSms(String phoneNumber, String title, String message) {
        String smsMessage = title + ": " + message;
        return sendSms(phoneNumber, smsMessage);
    }
}
