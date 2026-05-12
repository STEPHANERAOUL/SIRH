package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.LeaveBalance;
import com.todayholding.sirh.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    // Méthodes de base
    List<LeaveBalance> findByEmployee(Employee employee);
    List<LeaveBalance> findByEmployeeAndYear(Employee employee, int year);
    Optional<LeaveBalance> findByEmployeeAndLeaveTypeAndYear(Employee employee, LeaveType leaveType, int year);

    // Méthodes par ID d'employé
    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.employee.id = :employeeId")
    List<LeaveBalance> findByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.employee.id = :employeeId AND lb.year = :year")
    List<LeaveBalance> findByEmployeeIdAndYear(@Param("employeeId") Long employeeId, @Param("year") int year);

    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.employee.id = :employeeId AND lb.leaveType = :leaveType AND lb.year = :year")
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndYear(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") LeaveType leaveType,
            @Param("year") int year);

    // Méthodes par département
    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.employee.department.id = :departmentId AND lb.year = :year")
    List<LeaveBalance> findByDepartmentIdAndYear(@Param("departmentId") Long departmentId, @Param("year") int year);

    // Méthodes par année
    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.year = :year")
    List<LeaveBalance> findByYear(@Param("year") int year);

    // Méthodes pour plusieurs employés
    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.employee.id IN :employeeIds AND lb.year = :year")
    List<LeaveBalance> findByEmployeeIdsAndYear(@Param("employeeIds") List<Long> employeeIds, @Param("year") int year);

    // Méthodes pour mettre à jour les soldes
    @Modifying
    @Query("UPDATE LeaveBalance lb SET lb.used = lb.used + :days, lb.balance = lb.accrued + lb.carriedOver - (lb.used + :days) " +
            "WHERE lb.employee.id = :employeeId AND lb.leaveType = :leaveType AND lb.year = :year")
    void incrementUsedDays(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") LeaveType leaveType,
            @Param("year") int year,
            @Param("days") int days);

    @Modifying
    @Query("UPDATE LeaveBalance lb SET lb.used = lb.used - :days, lb.balance = lb.accrued + lb.carriedOver - (lb.used - :days) " +
            "WHERE lb.employee.id = :employeeId AND lb.leaveType = :leaveType AND lb.year = :year")
    void decrementUsedDays(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") LeaveType leaveType,
            @Param("year") int year,
            @Param("days") int days);

    @Modifying
    @Query("UPDATE LeaveBalance lb SET lb.accrued = lb.accrued + :days, lb.balance = lb.balance + :days " +
            "WHERE lb.employee.id = :employeeId AND lb.leaveType = :leaveType AND lb.year = :year")
    void incrementAccruedDays(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") LeaveType leaveType,
            @Param("year") int year,
            @Param("days") double days);

    // Méthodes pour initialiser les soldes
    @Modifying
    @Query(nativeQuery = true,
            value = "INSERT INTO leave_balances (employee_id, leave_type, year, accrued, used, carried_over, balance, last_updated) " +
                    "SELECT :employeeId, :leaveType, :year, :defaultDays, 0, 0, :defaultDays, CURRENT_DATE " +
                    "WHERE NOT EXISTS (SELECT 1 FROM leave_balances WHERE employee_id = :employeeId AND leave_type = :leaveType AND year = :year)")
    void initializeLeaveBalanceIfNotExists(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") String leaveType,
            @Param("year") int year,
            @Param("defaultDays") double defaultDays);

    // Méthodes pour les rapports
    @Query("SELECT lb.leaveType as leaveType, SUM(lb.balance) as totalBalance, SUM(lb.used) as totalUsed, SUM(lb.accrued) as totalAccrued " +
            "FROM LeaveBalance lb WHERE lb.year = :year GROUP BY lb.leaveType")
    List<Object[]> getLeaveBalanceSummaryByType(@Param("year") int year);

    @Query("SELECT lb.employee.department.id as departmentId, lb.leaveType as leaveType, " +
            "SUM(lb.balance) as totalBalance, SUM(lb.used) as totalUsed " +
            "FROM LeaveBalance lb WHERE lb.year = :year GROUP BY lb.employee.department.id, lb.leaveType")
    List<Object[]> getLeaveBalanceSummaryByDepartmentAndType(@Param("year") int year);

    List<LeaveBalance> findInconsistentBalances();

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndYear(Long employeeId, String leaveType, int year);

}