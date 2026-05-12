package com.todayholding.sirh.service;


import com.todayholding.sirh.model.Holiday;
import com.todayholding.sirh.repository.HolidayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CalendarService {
    @Autowired
    private HolidayRepository holidayRepository;

    public boolean isWorkingDay(LocalDate date, String countryCode) {
        // Vérifier si c'est un week-end
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }

        // Vérifier si c'est un jour férié
        List<Holiday> holidays = holidayRepository.findByDateAndCountryCode(date, countryCode);
        return holidays.isEmpty();
    }

    public boolean isHoliday(LocalDate date, String countryCode) {
        List<Holiday> holidays = holidayRepository.findByDateAndCountryCode(date, countryCode);
        return !holidays.isEmpty();
    }

    public List<LocalDate> getWorkingDaysBetween(LocalDate startDate, LocalDate endDate, String countryCode) {
        return Stream.iterate(startDate, date -> date.plusDays(1))
                .limit(endDate.toEpochDay() - startDate.toEpochDay() + 1)
                .filter(date -> isWorkingDay(date, countryCode))
                .collect(Collectors.toList());
    }

    public List<LocalDate> getHolidaysBetween(LocalDate startDate, LocalDate endDate, String countryCode) {
        return holidayRepository.findByDateBetweenAndCountryCode(startDate, endDate, countryCode)
                .stream()
                .map(Holiday::getDate)
                .collect(Collectors.toList());
    }

    public int countWorkingDaysBetween(LocalDate startDate, LocalDate endDate, String countryCode) {
        return (int) Stream.iterate(startDate, date -> date.plusDays(1))
                .limit(endDate.toEpochDay() - startDate.toEpochDay() + 1)
                .filter(date -> isWorkingDay(date, countryCode))
                .count();
    }

    public List<Holiday> getUpcomingHolidays(String countryCode, int limit) {
        LocalDate today = LocalDate.now();
        return holidayRepository.findByDateAfterAndCountryCodeOrderByDateAsc(countryCode, today)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
}
