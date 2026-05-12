package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.HolidayRequest;
import com.todayholding.sirh.dto.response.HolidayResponse;
import com.todayholding.sirh.model.Holiday;
import com.todayholding.sirh.repository.HolidayRepository;
import com.todayholding.sirh.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des jours fériés.
 * Permet de créer, mettre à jour, supprimer et rechercher des jours fériés,
 * ainsi que de vérifier si une date est un jour férié ou ouvré.
 */
@Service
public class HolidayService {

    @Autowired
    private HolidayRepository holidayRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Crée un nouveau jour férié.
     * @param holidayRequest Requête contenant les détails du jour férié.
     * @return Réponse avec les détails du jour férié créé.
     */
    @Transactional
    public HolidayResponse createHoliday(HolidayRequest holidayRequest) {
        // Vérifier si un jour férié existe déjà pour cette date et ce pays
        boolean exists = holidayRepository.existsByDateAndCountryCode(
                holidayRequest.getDate(),
                holidayRequest.getCountryCode()
        );
        if (exists) {
            throw new RuntimeException("Un jour férié existe déjà pour cette date et ce pays");
        }

        Holiday holiday = Holiday.builder()
                .name(holidayRequest.getName())
                .date(holidayRequest.getDate())
                .countryCode(holidayRequest.getCountryCode())
                .stateCode(holidayRequest.getStateCode())
                .description(holidayRequest.getDescription())
                .isActive(holidayRequest.isActive())
                .type(holidayRequest.getType())
                .isRecurring(holidayRequest.isRecurring())
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        Holiday savedHoliday = holidayRepository.save(holiday);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_HOLIDAY",
                "Holiday",
                savedHoliday.getId(),
                null,
                "Jour férié créé: " + savedHoliday.getName() + " (" + savedHoliday.getDate() + ")",
                null
        );

        return mapToHolidayResponse(savedHoliday);
    }

    /**
     * Récupère tous les jours fériés avec pagination.
     * @param countryCode Filtre par code du pays (optionnel).
     * @param stateCode Filtre par code de l'état/region (optionnel).
     * @param startDate Filtre par date de début (optionnel).
     * @param endDate Filtre par date de fin (optionnel).
     * @param pageable Paramètres de pagination.
     * @return Page de jours fériés.
     */
    public Page<HolidayResponse> getAllHolidays(
            String countryCode, String stateCode, LocalDate startDate, LocalDate endDate, Pageable pageable) {

        Page<Holiday> holidays;
        if (countryCode != null && stateCode != null && startDate != null && endDate != null) {
            holidays = holidayRepository.findByCountryCodeAndStateCodeAndDateBetween(
                    countryCode, stateCode, startDate, endDate, pageable);
        } else if (countryCode != null && startDate != null && endDate != null) {
            holidays = holidayRepository.findByCountryCodeAndDateBetween(
                    countryCode, startDate, endDate, pageable);
        } else if (countryCode != null && stateCode != null) {
            holidays = holidayRepository.findByCountryCodeAndStateCode(countryCode, stateCode, pageable);
        } else if (countryCode != null) {
            holidays = holidayRepository.findByCountryCode(countryCode, pageable);
        } else if (startDate != null && endDate != null) {
            holidays = holidayRepository.findByDateBetween(startDate, endDate, pageable);
        } else {
            holidays = holidayRepository.findAll(pageable);
        }

        return holidays.map(this::mapToHolidayResponse);
    }

    /**
     * Récupère un jour férié par son ID.
     * @param id ID du jour férié.
     * @return Réponse avec les détails du jour férié.
     */
    public Optional<HolidayResponse> getHolidayById(Long id) {
        return holidayRepository.findById(id)
                .map(this::mapToHolidayResponse);
    }

    /**
     * Récupère les jours fériés par date.
     * @param date Date à filtrer.
     * @return Liste des jours fériés pour cette date.
     */
    public List<HolidayResponse> getHolidaysByDate(LocalDate date) {
        return holidayRepository.findByDate(date).stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les jours fériés par pays.
     * @param countryCode Code du pays.
     * @param startDate Date de début (optionnelle).
     * @param endDate Date de fin (optionnelle).
     * @param pageable Paramètres de pagination.
     * @return Page de jours fériés pour ce pays.
     */
    public Page<HolidayResponse> getHolidaysByCountry(
            String countryCode, LocalDate startDate, LocalDate endDate, Pageable pageable) {

        if (startDate != null && endDate != null) {
            return holidayRepository.findByCountryCodeAndDateBetween(
                            countryCode, startDate, endDate, pageable)
                    .map(this::mapToHolidayResponse);
        } else {
            return holidayRepository.findByCountryCode(countryCode, pageable)
                    .map(this::mapToHolidayResponse);
        }
    }

    /**
     * Récupère les jours fériés par pays et état/region.
     * @param countryCode Code du pays.
     * @param stateCode Code de l'état/region.
     * @param pageable Paramètres de pagination.
     * @return Page de jours fériés pour ce pays et cet état.
     */
    public Page<HolidayResponse> getHolidaysByCountryAndState(
            String countryCode, String stateCode, Pageable pageable) {
        return holidayRepository.findByCountryCodeAndStateCode(countryCode, stateCode, pageable)
                .map(this::mapToHolidayResponse);
    }

    /**
     * Récupère les jours fériés par type.
     * @param type Type de jour férié (NATIONAL, REGIONAL, LOCAL).
     * @param pageable Paramètres de pagination.
     * @return Page de jours fériés de ce type.
     */
    public Page<HolidayResponse> getHolidaysByType(String type, Pageable pageable) {
        return holidayRepository.findByType(type, pageable)
                .map(this::mapToHolidayResponse);
    }

    /**
     * Vérifie si une date est un jour férié pour un pays donné.
     * @param date Date à vérifier.
     * @param countryCode Code du pays.
     * @return true si la date est un jour férié, false sinon.
     */
    public boolean isHoliday(LocalDate date, String countryCode) {
        return holidayRepository.existsByDateAndCountryCode(date, countryCode);
    }

    /**
     * Vérifie si une date est un jour férié pour un pays et un état/region donnés.
     * @param date Date à vérifier.
     * @param countryCode Code du pays.
     * @param stateCode Code de l'état/region.
     * @return true si la date est un jour férié, false sinon.
     */
    public boolean isHoliday(LocalDate date, String countryCode, String stateCode) {
        return holidayRepository.existsByDateAndCountryCodeAndStateCode(date, countryCode, stateCode);
    }

    /**
     * Vérifie si une date est un jour ouvré (pas un week-end ou un jour férié).
     * @param date Date à vérifier.
     * @param countryCode Code du pays.
     * @return true si la date est un jour ouvré, false sinon.
     */
    public boolean isWorkingDay(LocalDate date, String countryCode) {
        // Vérifier si c'est un week-end
        java.time.DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == java.time.DayOfWeek.SATURDAY || dayOfWeek == java.time.DayOfWeek.SUNDAY) {
            return false;
        }

        // Vérifier si c'est un jour férié
        return !isHoliday(date, countryCode);
    }

    /**
     * Vérifie si une date est un jour ouvré pour un pays et un état/region donnés.
     * @param date Date à vérifier.
     * @param countryCode Code du pays.
     * @param stateCode Code de l'état/region.
     * @return true si la date est un jour ouvré, false sinon.
     */
    public boolean isWorkingDay(LocalDate date, String countryCode, String stateCode) {
        // Vérifier si c'est un week-end
        java.time.DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == java.time.DayOfWeek.SATURDAY || dayOfWeek == java.time.DayOfWeek.SUNDAY) {
            return false;
        }

        // Vérifier si c'est un jour férié
        return !isHoliday(date, countryCode, stateCode);
    }

    /**
     * Calcule le nombre de jours ouvrés entre deux dates.
     * @param startDate Date de début.
     * @param endDate Date de fin.
     * @param countryCode Code du pays.
     * @return Nombre de jours ouvrés.
     */
    public long countWorkingDays(LocalDate startDate, LocalDate endDate, String countryCode) {
        long workingDays = 0;
        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {
            if (isWorkingDay(date, countryCode)) {
                workingDays++;
            }
            date = date.plusDays(1);
        }

        return workingDays;
    }

    /**
     * Calcule le nombre de jours ouvrés entre deux dates pour un pays et un état/region donnés.
     * @param startDate Date de début.
     * @param endDate Date de fin.
     * @param countryCode Code du pays.
     * @param stateCode Code de l'état/region.
     * @return Nombre de jours ouvrés.
     */
    public long countWorkingDays(LocalDate startDate, LocalDate endDate, String countryCode, String stateCode) {
        long workingDays = 0;
        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {
            if (isWorkingDay(date, countryCode, stateCode)) {
                workingDays++;
            }
            date = date.plusDays(1);
        }

        return workingDays;
    }

    /**
     * Met à jour un jour férié.
     * @param id ID du jour férié à mettre à jour.
     * @param holidayRequest Requête contenant les nouveaux détails du jour férié.
     * @return Réponse avec les détails du jour férié mis à jour.
     */
    @Transactional
    public HolidayResponse updateHoliday(Long id, HolidayRequest holidayRequest) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jour férié non trouvé"));

        // Vérifier si un autre jour férié existe déjà pour cette date et ce pays
        if (!holiday.getDate().equals(holidayRequest.getDate()) ||
                !holiday.getCountryCode().equals(holidayRequest.getCountryCode())) {
            boolean exists = holidayRepository.existsByDateAndCountryCode(
                    holidayRequest.getDate(),
                    holidayRequest.getCountryCode()
            );
            if (exists) {
                throw new RuntimeException("Un jour férié existe déjà pour cette date et ce pays");
            }
        }

        holiday.setName(holidayRequest.getName());
        holiday.setDate(holidayRequest.getDate());
        holiday.setCountryCode(holidayRequest.getCountryCode());
        holiday.setStateCode(holidayRequest.getStateCode());
        holiday.setDescription(holidayRequest.getDescription());
        holiday.setIsActive(holidayRequest.isActive());
        holiday.setType(holidayRequest.getType());
        holiday.setIsRecurring(holidayRequest.isRecurring());
        holiday.setUpdatedAt(LocalDateTime.now());
        holiday.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Holiday updatedHoliday = holidayRepository.save(holiday);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_HOLIDAY",
                "Holiday",
                updatedHoliday.getId(),
                null,
                "Jour férié mis à jour: " + updatedHoliday.getName(),
                null
        );

        return mapToHolidayResponse(updatedHoliday);
    }

    /**
     * Supprime un jour férié.
     * @param id ID du jour férié à supprimer.
     */
    @Transactional
    public void deleteHoliday(Long id) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jour férié non trouvé"));

        holidayRepository.delete(holiday);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_HOLIDAY",
                "Holiday",
                id,
                null,
                "Jour férié supprimé: " + holiday.getName(),
                null
        );
    }

    /**
     * Active un jour férié.
     * @param id ID du jour férié à activer.
     * @return Réponse avec les détails du jour férié activé.
     */
    @Transactional
    public HolidayResponse activateHoliday(Long id) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jour férié non trouvé"));

        holiday.setActive(true);
        holiday.setUpdatedAt(LocalDateTime.now());
        holiday.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Holiday updatedHoliday = holidayRepository.save(holiday);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "ACTIVATE_HOLIDAY",
                "Holiday",
                updatedHoliday.getId(),
                null,
                "Jour férié activé: " + updatedHoliday.getName(),
                null
        );

        return mapToHolidayResponse(updatedHoliday);
    }

    /**
     * Désactive un jour férié.
     * @param id ID du jour férié à désactiver.
     * @return Réponse avec les détails du jour férié désactivé.
     */
    @Transactional
    public HolidayResponse deactivateHoliday(Long id) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jour férié non trouvé"));

        holiday.setActive(false);
        holiday.setUpdatedAt(LocalDateTime.now());
        holiday.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Holiday updatedHoliday = holidayRepository.save(holiday);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DEACTIVATE_HOLIDAY",
                "Holiday",
                updatedHoliday.getId(),
                null,
                "Jour férié désactivé: " + updatedHoliday.getName(),
                null
        );

        return mapToHolidayResponse(updatedHoliday);
    }

    /**
     * Récupère les jours fériés actifs.
     * @return Liste des jours fériés actifs.
     */
    public List<HolidayResponse> getActiveHolidays() {
        return holidayRepository.findByIsActiveTrue().stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les jours fériés récurrents.
     * @return Liste des jours fériés récurrents.
     */
    public List<HolidayResponse> getRecurringHolidays() {
        return holidayRepository.findByIsRecurringTrue().stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les jours fériés par année.
     * @param year Année.
     * @param countryCode Code du pays.
     * @return Liste des jours fériés pour cette année et ce pays.
     */
    public List<HolidayResponse> getHolidaysByYear(int year, String countryCode) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        return holidayRepository.findByCountryCodeAndDateBetween(countryCode, startDate, endDate).stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les jours fériés par mois.
     * @param yearMonth Année et mois (ex: "2024-05").
     * @param countryCode Code du pays.
     * @return Liste des jours fériés pour ce mois et ce pays.
     */
    public List<HolidayResponse> getHolidaysByMonth(YearMonth yearMonth, String countryCode) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        return holidayRepository.findByCountryCodeAndDateBetween(countryCode, startDate, endDate).stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    /**
     * Recherche des jours fériés par nom ou description.
     * @param query Requête de recherche.
     * @param pageable Paramètres de pagination.
     * @return Page de jours fériés correspondant à la recherche.
     */
    public Page<HolidayResponse> searchHolidays(String query, Pageable pageable) {
        return holidayRepository.searchByNameOrDescription(query, pageable)
                .map(this::mapToHolidayResponse);
    }

    /**
     * Récupère les pays avec des jours fériés définis.
     * @return Liste des codes de pays.
     */
    public List<String> getCountriesWithHolidays() {
        return holidayRepository.findDistinctCountryCodes();
    }

    /**
     * Récupère les types de jours fériés.
     * @return Liste des types.
     */
    public List<String> getHolidayTypes() {
        return holidayRepository.findDistinctTypes();
    }

    /**
     * Convertit une entité Holiday en HolidayResponse.
     */
    private HolidayResponse mapToHolidayResponse(Holiday holiday) {
        return HolidayResponse.builder()
                .id(holiday.getId())
                .name(holiday.getName())
                .date(holiday.getDate())
                .countryCode(holiday.getCountryCode())
                .stateCode(holiday.getStateCode())
                .description(holiday.getDescription())
                .isActive(holiday.isActive())
                .type(holiday.getType())
                .isRecurring(holiday.isRecurring())
                .createdAt(holiday.getCreatedAt())
                .createdBy(holiday.getCreatedBy())
                .updatedAt(holiday.getUpdatedAt())
                .updatedBy(holiday.getUpdatedBy())
                .build();
    }
}