package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.HolidayRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.HolidayResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.HolidayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/holidays")
@Tag(name = "Jours Fériés", description = "Endpoints pour la gestion des jours fériés")
public class HolidayController {
    @Autowired
    private HolidayService holidayService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un jour férié", description = "Crée un nouveau jour férié")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<HolidayResponse>> createHoliday(
            @Valid @RequestBody HolidayRequest holidayRequest,
            HttpServletRequest request) {
        try {
            HolidayResponse response = holidayService.createHoliday(holidayRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_HOLIDAY",
                    "Holiday",
                    response.getId(),
                    null,
                    "Jour férié créé: " + response.getName() + " (" + response.getDate() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jour férié créé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création du jour férié: " + e.getMessage(), "HOLIDAY_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les jours fériés", description = "Récupère la liste de tous les jours fériés avec pagination")
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<HolidayResponse>>> getAllHolidays(
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String stateCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<HolidayResponse> holidays = holidayService.getAllHolidays(
                    countryCode, stateCode, startDate, endDate, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_HOLIDAYS",
                    "Holiday",
                    null,
                    null,
                    "Liste des jours fériés récupérée (pays: " + countryCode +
                            ", état: " + stateCode +
                            ", période: " + startDate + " à " + endDate + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des jours fériés récupérée avec succès", holidays));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des jours fériés: " + e.getMessage(), "HOLIDAY_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un jour férié par ID", description = "Récupère les détails d'un jour férié spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<HolidayResponse>> getHolidayById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return holidayService.getHolidayById(id)
                    .map(holiday -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_HOLIDAY",
                                "Holiday",
                                holiday.getId(),
                                null,
                                "Jour férié consulté: " + holiday.getName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Jour férié trouvé", holiday));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du jour férié: " + e.getMessage(), "HOLIDAY_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les jours fériés par date", description = "Récupère les jours fériés pour une date spécifique")
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<HolidayResponse>>> getHolidaysByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        try {
            List<HolidayResponse> holidays = holidayService.getHolidaysByDate(date);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_HOLIDAYS_BY_DATE",
                    "Holiday",
                    null,
                    null,
                    "Jours fériés pour la date " + date + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jours fériés par date récupérés avec succès", holidays));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des jours fériés par date: " + e.getMessage(), "HOLIDAYS_BY_DATE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les jours fériés par pays", description = "Récupère les jours fériés pour un pays spécifique")
    @GetMapping("/country/{countryCode}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<HolidayResponse>>> getHolidaysByCountry(
            @PathVariable String countryCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<HolidayResponse> holidays = holidayService.getHolidaysByCountry(
                    countryCode, startDate, endDate, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_HOLIDAYS_BY_COUNTRY",
                    "Holiday",
                    null,
                    null,
                    "Jours fériés pour le pays " + countryCode +
                            (startDate != null && endDate != null ? " entre " + startDate + " et " + endDate : "") + " récupérés",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jours fériés par pays récupérés avec succès", holidays));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des jours fériés par pays: " + e.getMessage(), "HOLIDAYS_BY_COUNTRY_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier si une date est un jour férié", description = "Vérifie si une date spécifique est un jour férié")
    @GetMapping("/check")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> isHoliday(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            boolean isHoliday = holidayService.isHoliday(date, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_HOLIDAY",
                    "Holiday",
                    null,
                    null,
                    "Vérification si la date " + date + " est un jour férié pour le pays " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification effectuée: " + (isHoliday ? "C'est un jour férié" : "Ce n'est pas un jour férié"),
                    isHoliday
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification du jour férié: " + e.getMessage(), "HOLIDAY_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier si une date est un jour ouvré", description = "Vérifie si une date spécifique est un jour ouvré (pas un week-end ou jour férié)")
    @GetMapping("/check-working-day")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<Boolean>> isWorkingDay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "CM") String countryCode,
            HttpServletRequest request) {
        try {
            boolean isWorkingDay = holidayService.isWorkingDay(date, countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CHECK_WORKING_DAY",
                    "Holiday",
                    null,
                    null,
                    "Vérification si la date " + date + " est un jour ouvré pour le pays " + countryCode,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification effectuée: " + (isWorkingDay ? "C'est un jour ouvré" : "Ce n'est pas un jour ouvré"),
                    isWorkingDay
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification du jour ouvré: " + e.getMessage(), "WORKING_DAY_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un jour férié", description = "Met à jour un jour férié existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<HolidayResponse>> updateHoliday(
            @PathVariable Long id,
            @Valid @RequestBody HolidayRequest holidayRequest,
            HttpServletRequest request) {
        try {
            HolidayResponse response = holidayService.updateHoliday(id, holidayRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_HOLIDAY",
                    "Holiday",
                    response.getId(),
                    null,
                    "Jour férié mis à jour: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jour férié mis à jour avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour du jour férié: " + e.getMessage(), "HOLIDAY_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un jour férié", description = "Supprime un jour férié")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(@PathVariable Long id, HttpServletRequest request) {
        try {
            HolidayResponse holiday = holidayService.getHolidayById(id)
                    .orElseThrow(() -> new RuntimeException("Jour férié non trouvé"));

            holidayService.deleteHoliday(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_HOLIDAY",
                    "Holiday",
                    id,
                    null,
                    "Jour férié supprimé: " + holiday.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jour férié supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du jour férié: " + e.getMessage(), "HOLIDAY_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Activer un jour férié", description = "Active un jour férié désactivé")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<HolidayResponse>> activateHoliday(@PathVariable Long id, HttpServletRequest request) {
        try {
            HolidayResponse response = holidayService.activateHoliday(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "ACTIVATE_HOLIDAY",
                    "Holiday",
                    response.getId(),
                    null,
                    "Jour férié activé: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jour férié activé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'activation du jour férié: " + e.getMessage(), "HOLIDAY_ACTIVATION_FAILED")
            );
        }
    }

    @Operation(summary = "Désactiver un jour férié", description = "Désactive un jour férié")
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<HolidayResponse>> deactivateHoliday(@PathVariable Long id, HttpServletRequest request) {
        try {
            HolidayResponse response = holidayService.deactivateHoliday(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DEACTIVATE_HOLIDAY",
                    "Holiday",
                    response.getId(),
                    null,
                    "Jour férié désactivé: " + response.getName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Jour férié désactivé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la désactivation du jour férié: " + e.getMessage(), "HOLIDAY_DEACTIVATION_FAILED")
            );
        }
    }
}