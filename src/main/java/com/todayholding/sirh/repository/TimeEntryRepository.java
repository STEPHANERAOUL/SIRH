package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.TimeEntry;
import com.todayholding.sirh.model.TimeEntryStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des pointages.
 */
@Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    Optional<TimeEntry> findByEmployeeIdAndEndTimeIsNull(Long employeeId);

    List<TimeEntry> findByEmployeeId(Long employeeId);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id = :employeeId AND te.startTime BETWEEN :startTime AND :endTime")
    List<TimeEntry> findByEmployeeIdAndStartTimeBetween(
            @Param("employeeId") Long employeeId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id IN :employeeIds AND te.startTime BETWEEN :startTime AND :endTime")
    List<TimeEntry> findByEmployeeIdInAndStartTimeBetween(
            @Param("employeeIds") List<Long> employeeIds,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT te FROM TimeEntry te WHERE te.startTime BETWEEN :startTime AND :endTime")
    List<TimeEntry> findByStartTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT te FROM TimeEntry te WHERE DATE(te.startTime) = :date")
    List<TimeEntry> findByDate(@Param("date") LocalDate date);

    @Query("SELECT te FROM TimeEntry te WHERE DATE(te.startTime) BETWEEN :startDate AND :endDate")
    List<TimeEntry> findByDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id = :employeeId AND DATE(te.startTime) = :date")
    List<TimeEntry> findByEmployeeIdAndDate(@Param("employeeId") Long employeeId, @Param("date") LocalDate date);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id = :employeeId AND DATE(te.startTime) BETWEEN :startDate AND :endDate")
    List<TimeEntry> findByEmployeeIdAndDateBetween(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT te FROM TimeEntry te WHERE te.status = :status")
    List<TimeEntry> findByStatus(@Param("status") TimeEntryStatus status);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id = :employeeId AND te.status = :status")
    List<TimeEntry> findByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, @Param("status") TimeEntryStatus status);

    @EntityGraph(attributePaths = {"employee", "employee.user", "employee.department"})
    Optional<TimeEntry> findWithEmployeeById(Long id);

    @Modifying
    @Query("UPDATE TimeEntry te SET te.endTime = :endTime, te.durationSeconds = :duration, te.status = :status WHERE te.id = :id")
    void updateEndTimeAndDuration(
            @Param("id") Long id,
            @Param("endTime") LocalDateTime endTime,
            @Param("duration") long duration,
            @Param("status") TimeEntryStatus status);

    @Query("SELECT COUNT(te) FROM TimeEntry te WHERE te.employee.id = :employeeId AND DATE(te.startTime) = :date")
    long countByEmployeeIdAndDate(@Param("employeeId") Long employeeId, @Param("date") LocalDate date);

    @Query("SELECT SUM(te.durationSeconds) FROM TimeEntry te WHERE te.employee.id = :employeeId AND DATE(te.startTime) BETWEEN :startDate AND :endDate")
    Long sumDurationByEmployeeIdAndDateBetween(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT te FROM TimeEntry te WHERE te.employee.id = :employeeId ORDER BY te.startTime DESC LIMIT 5")
    List<TimeEntry> findTop5ByEmployeeIdOrderByStartTimeDesc(@Param("employeeId") Long employeeId);

    @Query("SELECT te FROM TimeEntry te ORDER BY te.startTime DESC LIMIT 5")
    List<TimeEntry> findTop5ByOrderByStartTimeDesc();

    @Query(nativeQuery = true,
            value = "SELECT * FROM time_entries te WHERE te.employee_id = :employeeId AND " +
                    "te.start_time BETWEEN :startTime AND :endTime ORDER BY te.start_time")
    List<TimeEntry> findByEmployeeIdAndTimeRange(
            @Param("employeeId") Long employeeId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}