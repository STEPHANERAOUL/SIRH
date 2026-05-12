package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.UtilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/utils")
@Tag(name = "Utilitaires", description = "Endpoints pour les utilitaires système (génération de matricules, vérifications, etc.)")
public class UtilityController {

    @Autowired
    private UtilityService utilityService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Générer un matricule unique", description = "Génère un matricule unique pour un nouvel employé")
    @GetMapping("/generate-matricule")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<String>> generateMatricule(HttpServletRequest request) {
        try {
            String matricule = utilityService.generateMatricule();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "GENERATE_MATRICULE",
                    "Utility",
                    null,
                    null,
                    "Matricule généré: " + matricule,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Matricule généré avec succès", matricule));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la génération du matricule: " + e.getMessage(), "MATRICULE_GENERATION_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la disponibilité d'un matricule", description = "Vérifie si un matricule est déjà utilisé")
    @GetMapping("/check-matricule")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> checkMatriculeAvailability(
            @RequestParam String matricule,
            HttpServletRequest request) {
        try {
            boolean isAvailable = utilityService.isMatriculeAvailable(matricule);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_MATRICULE_AVAILABILITY",
                    "Utility",
                    null,
                    null,
                    "Disponibilité du matricule vérifiée: " + matricule + " -> " + (isAvailable ? "Disponible" : "Indisponible"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Disponibilité du matricule vérifiée",
                    isAvailable
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification du matricule: " + e.getMessage(), "MATRICULE_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la disponibilité d'un nom d'utilisateur", description = "Vérifie si un nom d'utilisateur est déjà utilisé")
    @GetMapping("/check-username")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> checkUsernameAvailability(
            @RequestParam String username,
            HttpServletRequest request) {
        try {
            boolean isAvailable = utilityService.isUsernameAvailable(username);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_USERNAME_AVAILABILITY",
                    "Utility",
                    null,
                    null,
                    "Disponibilité du nom d'utilisateur vérifiée: " + username + " -> " + (isAvailable ? "Disponible" : "Indisponible"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Disponibilité du nom d'utilisateur vérifiée",
                    isAvailable
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification du nom d'utilisateur: " + e.getMessage(), "USERNAME_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la disponibilité d'un email", description = "Vérifie si un email est déjà utilisé")
    @GetMapping("/check-email")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @RequestParam String email,
            HttpServletRequest request) {
        try {
            boolean isAvailable = utilityService.isEmailAvailable(email);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_EMAIL_AVAILABILITY",
                    "Utility",
                    null,
                    null,
                    "Disponibilité de l'email vérifiée: " + email + " -> " + (isAvailable ? "Disponible" : "Indisponible"),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Disponibilité de l'email vérifiée",
                    isAvailable
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de l'email: " + e.getMessage(), "EMAIL_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la force d'un mot de passe", description = "Vérifie si un mot de passe respecte les règles de sécurité")
    @PostMapping("/check-password-strength")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkPasswordStrength(
            @RequestParam String password,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = utilityService.checkPasswordStrength(password);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_PASSWORD_STRENGTH",
                    "Utility",
                    null,
                    null,
                    "Force du mot de passe vérifiée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Force du mot de passe vérifiée",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la force du mot de passe: " + e.getMessage(), "PASSWORD_STRENGTH_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un mot de passe aléatoire", description = "Génère un mot de passe aléatoire respectant les règles de sécurité")
    @GetMapping("/generate-password")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<String>> generateRandomPassword(HttpServletRequest request) {
        try {
            String password = utilityService.generateRandomPassword();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "GENERATE_RANDOM_PASSWORD",
                    "Utility",
                    null,
                    null,
                    "Mot de passe aléatoire généré",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Mot de passe généré avec succès", password));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la génération du mot de passe: " + e.getMessage(), "PASSWORD_GENERATION_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier si une date est un jour ouvré", description = "Vérifie si une date est un jour ouvré (pas un week-end ou jour férié)")
    @GetMapping("/check-working-day")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> checkWorkingDay(
            @RequestParam String date,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            boolean isWorkingDay = utilityService.isWorkingDay(date, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_WORKING_DAY",
                    "Utility",
                    null,
                    null,
                    "Vérification si la date " + date + " est un jour ouvré pour le pays " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification du jour ouvré effectuée",
                    isWorkingDay
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la vérification du jour ouvré: " + e.getMessage(), "WORKING_DAY_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Calculer le nombre de jours ouvrés entre deux dates", description = "Calcule le nombre de jours ouvrés entre deux dates (en excluant les week-ends et jours fériés)")
    @GetMapping("/count-working-days")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Long>> countWorkingDays(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            long workingDays = utilityService.countWorkingDays(startDate, endDate, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "COUNT_WORKING_DAYS",
                    "Utility",
                    null,
                    null,
                    "Nombre de jours ouvrés calculé entre " + startDate + " et " + endDate + " pour le pays " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Nombre de jours ouvrés calculé avec succès",
                    workingDays
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du calcul des jours ouvrés: " + e.getMessage(), "WORKING_DAYS_COUNT_FAILED")
            );
        }
    }

    @Operation(summary = "Convertir un montant dans une autre devise", description = "Convertit un montant d'une devise à une autre (simulation)")
    @GetMapping("/convert-currency")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> convertCurrency(
            @RequestParam double amount,
            @RequestParam String fromCurrency,
            @RequestParam String toCurrency,
            HttpServletRequest request) {
        try {
            Map<String, Object> result = utilityService.convertCurrency(amount, fromCurrency, toCurrency);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CONVERT_CURRENCY",
                    "Utility",
                    null,
                    null,
                    "Conversion de " + amount + " " + fromCurrency + " en " + toCurrency + " effectuée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Conversion de devise effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la conversion de devise: " + e.getMessage(), "CURRENCY_CONVERSION_FAILED")
            );
        }
    }
}