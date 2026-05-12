package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.TimeEntryRequest;
import com.todayholding.sirh.dto.request.TimeEntryStopRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.TimeEntryResponse;
import com.todayholding.sirh.dto.response.TimeEntrySummaryResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.TimeEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/time-entries")
@Tag(name = "Pointages", description = "Endpoints pour la gestion des pointages")
public class TimeEntryController {
    @Autowired
    private TimeEntryService timeEntryService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un pointage (début)", description = "Enregistre un nouveau pointage pour l'employé connecté")
    @PostMapping("/start")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') " +
            "or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<TimeEntryResponse>> startTimeEntry(
            @Valid @RequestBody TimeEntryRequest timeEntryRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            TimeEntryResponse response = timeEntryService.startTimeEntry(timeEntryRequest, username);

            auditLogService.logAction(
                    username,
                    "START_TIME_ENTRY",
                    "TimeEntry",
                    response.getId(),
                    null,
                    "Pointage commencé: " + response.getId() + " à " + response.getStartTime(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointage commencé avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du début du pointage: " + e.getMessage(), "TIME_ENTRY_START_FAILED")
            );
        }
    }

    @Operation(summary = "Arrêter un pointage (fin)", description = "Arrête un pointage en cours pour l'employé connecté")
    @PostMapping("/stop")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')" +
            " or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<TimeEntryResponse>> stopTimeEntry(
            @Valid @RequestBody TimeEntryStopRequest stopRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            TimeEntryResponse response = timeEntryService.stopTimeEntry(stopRequest, username);

            auditLogService.logAction(

                    username,
                    "STOP_TIME_ENTRY",
                    "TimeEntry",
                    response.getId(),
                    null,
                    "Pointage arrêté: " + response.getId() + " à " + response.getEndTime() +
                            " (durée: " + response.getDurationFormatted() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointage arrêté avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'arrêt du pointage: " + e.getMessage(), "TIME_ENTRY_STOP_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les pointages", description = "Récupère la liste de tous les pointages avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getAllTimeEntries(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getAllTimeEntries(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_TIME_ENTRIES",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des pointages récupérée avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pointages: " + e.getMessage(), "TIME_ENTRIES_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un pointage par ID", description = "Récupère les détails d'un pointage spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<TimeEntryResponse>> getTimeEntryById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return timeEntryService.getTimeEntryById(id)
                    .map(timeEntry -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_TIME_ENTRY",
                                "TimeEntry",
                                timeEntry.getId(),
                                null,
                                "Pointage consulté: " + timeEntry.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Pointage trouvé", timeEntry));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du pointage: " + e.getMessage(), "TIME_ENTRY_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages de l'employé connecté", description = "Récupère les pointages de l'employé actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getMyTimeEntries(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getTimeEntriesByCurrentUser(username, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_TIME_ENTRIES",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos pointages récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos pointages: " + e.getMessage(), "MY_TIME_ENTRIES_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages par employé", description = "Récupère les pointages pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getTimeEntriesByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getTimeEntriesByEmployee(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRIES_BY_EMPLOYEE",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages pour l'employé " + employeeId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointages de l'employé récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pointages de l'employé: " + e.getMessage(), "TIME_ENTRIES_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages par date", description = "Récupère les pointages pour une date spécifique")
    @GetMapping("/date/{date}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getTimeEntriesByDate(
            @PathVariable String date,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            LocalDate localDate = LocalDate.parse(date);
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getTimeEntriesByDate(localDate, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRIES_BY_DATE",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages pour la date " + date + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointages par date récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Format de date invalide ou erreur lors de la récupération: " + e.getMessage(), "TIME_ENTRIES_BY_DATE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages par période", description = "Récupère les pointages pour une période spécifique")
    @GetMapping("/period")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getTimeEntriesByPeriod(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getTimeEntriesByPeriod(start, end, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRIES_BY_PERIOD",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages entre " + startDate + " et " + endDate + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointages par période récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Format de date invalide ou erreur lors de la récupération: " + e.getMessage(), "TIME_ENTRIES_BY_PERIOD_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages par département", description = "Récupère les pointages pour un département spécifique")
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<TimeEntrySummaryResponse>>> getTimeEntriesByDepartment(
            @PathVariable Long departmentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
            LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<TimeEntrySummaryResponse> timeEntries = timeEntryService.getTimeEntriesByDepartment(
                    departmentId, start, end, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRIES_BY_DEPARTMENT",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des pointages pour le département " + departmentId +
                            (start != null && end != null ? " entre " + startDate + " et " + endDate : "") + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointages du département récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la récupération des pointages du département: " + e.getMessage(), "TIME_ENTRIES_BY_DEPARTMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des pointages", description = "Récupère les statistiques sur les pointages (heures travaillées, retards, etc.)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTimeEntryStats(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        try {
            LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
            LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

            Map<String, Object> stats = timeEntryService.getTimeEntryStats(employeeId, departmentId, start, end);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_TIME_ENTRY_STATS",
                    "TimeEntry",
                    null,
                    null,
                    "Statistiques des pointages" +
                            (employeeId != null ? " pour l'employé " + employeeId : "") +
                            (departmentId != null ? " pour le département " + departmentId : "") +
                            (start != null && end != null ? " entre " + startDate + " et " + endDate : "") + " récupérées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des pointages récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des pointages: " + e.getMessage(), "TIME_ENTRY_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer le pointage en cours", description = "Récupère le pointage en cours pour l'employé connecté")
    @GetMapping("/current")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<TimeEntryResponse>> getCurrentTimeEntry(HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            return timeEntryService.getCurrentTimeEntry(username)
                    .map(timeEntry -> {
                        auditLogService.logAction(
                                username,
                                "VIEW_CURRENT_TIME_ENTRY",
                                "TimeEntry",
                                timeEntry.getId(),
                                null,
                                "Pointage en cours consulté: " + timeEntry.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Pointage en cours trouvé", timeEntry));
                    })
                    .orElseGet(() -> ResponseEntity.ok(ApiResponse.success("Aucun pointage en cours", null)));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du pointage en cours: " + e.getMessage(), "CURRENT_TIME_ENTRY_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les pointages récents", description = "Récupère les pointages récents pour l'employé connecté")
    @GetMapping("/recent")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<TimeEntrySummaryResponse>>> getRecentTimeEntries(
            @RequestParam(required = false, defaultValue = "5") int limit,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            List<TimeEntrySummaryResponse> timeEntries = timeEntryService.getRecentTimeEntries(username, limit);

            auditLogService.logAction(
                    username,
                    "VIEW_RECENT_TIME_ENTRIES",
                    "TimeEntry",
                    null,
                    null,
                    "Liste des " + limit + " pointages récents récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Pointages récents récupérés avec succès", timeEntries));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pointages récents: " + e.getMessage(), "RECENT_TIME_ENTRIES_FAILED")
            );
        }
    }
}