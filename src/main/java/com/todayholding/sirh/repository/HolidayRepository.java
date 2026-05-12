package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    // Méthodes de base
    List<Holiday> findByDate(LocalDate date);
    List<Holiday> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<Holiday> findByCountryCode(String countryCode);
    List<Holiday> findByCountryCodeAndIsActiveTrue(String countryCode);
    List<Holiday> findByIsActiveTrue();
    List<Holiday> findByIsNationalTrue();
    List<Holiday> findByIsRecurringTrue();

    // Méthodes combinées
    @Query("SELECT h FROM Holiday h WHERE h.date = :date AND h.countryCode = :countryCode AND h.isActive = true")
    List<Holiday> findByDateAndCountryCode(@Param("date") LocalDate date, @Param("countryCode") String countryCode);

    @Query("SELECT h FROM Holiday h WHERE h.date BETWEEN :startDate AND :endDate AND h.countryCode = :countryCode AND h.isActive = true")
    List<Holiday> findByDateBetweenAndCountryCode(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("countryCode") String countryCode);

    // Méthodes pour les jours fériés récurrents
    @Query("SELECT h FROM Holiday h WHERE h.isRecurring = true AND h.recurringType = 'ANNUEL' AND h.isActive = true")
    List<Holiday> findAnnualRecurringHolidays();

    @Query("SELECT h FROM Holiday h WHERE h.isRecurring = true AND h.recurringType = 'MENSUEL' AND h.isActive = true")
    List<Holiday> findMonthlyRecurringHolidays();

    // Méthodes pour les jours fériés à venir
    @Query("SELECT h FROM Holiday h WHERE h.date > CURRENT_DATE AND h.countryCode = :countryCode AND h.isActive = true ORDER BY h.date ASC")
    List<Holiday> findUpcomingHolidays(@Param("countryCode") String countryCode);

    @Query("SELECT h FROM Holiday h WHERE h.date > CURRENT_DATE AND h.date <= CURRENT_DATE + INTERVAL '30 days' AND h.countryCode = :countryCode AND h.isActive = true ORDER BY h.date ASC")
    List<Holiday> findUpcomingHolidaysInNext30Days(@Param("countryCode") String countryCode);

    // Méthodes pour vérifier si une date est un jour férié
    @Query("SELECT COUNT(h) > 0 FROM Holiday h WHERE h.date = :date AND h.countryCode = :countryCode AND h.isActive = true")
    boolean isHoliday(@Param("date") LocalDate date, @Param("countryCode") String countryCode);

    // Méthodes pour vérifier si une date est un jour ouvré
    @Query(nativeQuery = true,
            value = "SELECT COUNT(h) = 0 FROM holidays h WHERE h.date = :date AND h.country_code = :countryCode AND h.is_active = true " +
                    "AND EXTRACT(DOW FROM :date) NOT IN (0, 6)") // 0=Dimanche, 6=Samedi
    boolean isWorkingDay(@Param("date") LocalDate date, @Param("countryCode") String countryCode);

    // Méthodes pour les statistiques
    @Query("SELECT COUNT(h) FROM Holiday h WHERE h.countryCode = :countryCode AND h.isActive = true AND YEAR(h.date) = :year")
    long countByCountryCodeAndYear(@Param("countryCode") String countryCode, @Param("year") int year);

    // Méthodes de gestion
    @Modifying
    @Query("UPDATE Holiday h SET h.isActive = false WHERE h.id = :id")
    void deactivateHoliday(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Holiday h SET h.isActive = true WHERE h.id = :id")
    void activateHoliday(@Param("id") Long id);

    // Méthodes pour les jours fériés par état/région
    @Query("SELECT h FROM Holiday h WHERE h.stateCode = :stateCode AND h.isActive = true")
    List<Holiday> findByStateCode(@Param("stateCode") String stateCode);

    @Query("SELECT h FROM Holiday h WHERE h.countryCode = :countryCode AND h.stateCode = :stateCode AND h.isActive = true")
    List<Holiday> findByCountryCodeAndStateCode(@Param("countryCode") String countryCode, @Param("stateCode") String stateCode);

    boolean existsByDateAndCountryCode(LocalDate date, String countryCode);
}