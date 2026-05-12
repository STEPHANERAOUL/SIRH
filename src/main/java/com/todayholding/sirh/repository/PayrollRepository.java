package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Payroll;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des bulletins de paie.
 */
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    List<Payroll> findByEmployeeId(Long employeeId);

    Optional<Payroll> findByEmployeeIdAndMonth(Long employeeId, YearMonth month);

    List<Payroll> findByMonth(YearMonth month);

    @Query("SELECT p FROM Payroll p WHERE p.generatedAt BETWEEN :startDate AND :endDate")
    List<Payroll> findByGeneratedAtBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT p FROM Payroll p WHERE YEAR(p.generatedAt) = :year AND MONTH(p.generatedAt) = :month")
    List<Payroll> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT p FROM Payroll p WHERE p.employee.id = :employeeId AND YEAR(p.generatedAt) = :year")
    List<Payroll> findByEmployeeIdAndYear(@Param("employeeId") Long employeeId, @Param("year") int year);

    @EntityGraph(attributePaths = {"employee", "employee.user", "employee.department", "taxDetails", "taxDetails.tax"})
    Optional<Payroll> findWithEmployeeAndTaxDetailsById(Long id);

    @EntityGraph(attributePaths = {"employee"})
    List<Payroll> findAllWithEmployee();

    @Modifying
    @Query("UPDATE Payroll p SET p.bankTransferStatus = :status, p.bankTransferDate = CURRENT_TIMESTAMP, p.bankTransferReference = :reference WHERE p.id = :id")
    void updateBankTransferStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("reference") String reference);

    @Query("SELECT COUNT(p) FROM Payroll p WHERE p.month = :month")
    long countByMonth(@Param("month") YearMonth month);

    @Query("SELECT SUM(p.netSalary) FROM Payroll p WHERE p.month = :month")
    Double sumNetSalaryByMonth(@Param("month") YearMonth month);

    @Query("SELECT SUM(p.grossSalary) FROM Payroll p WHERE p.month = :month")
    Double sumGrossSalaryByMonth(@Param("month") YearMonth month);

    @Query("SELECT p FROM Payroll p WHERE p.bankTransferStatus = :status")
    List<Payroll> findByBankTransferStatus(@Param("status") String status);

    @Query("SELECT p FROM Payroll p WHERE p.bankTransferStatus = :status AND p.paymentMethod = :paymentMethod")
    List<Payroll> findByBankTransferStatusAndPaymentMethod(
            @Param("status") String status,
            @Param("paymentMethod") String paymentMethod);

    @Query("SELECT p FROM Payroll p WHERE p.employee.id = :employeeId ORDER BY p.generatedAt DESC LIMIT 5")
    List<Payroll> findTop5ByEmployeeIdOrderByGeneratedAtDesc(@Param("employeeId") Long employeeId);

    @Query("SELECT p FROM Payroll p ORDER BY p.generatedAt DESC LIMIT 5")
    List<Payroll> findTop5ByOrderByGeneratedAtDesc();

    @Query(nativeQuery = true,
            value = "SELECT * FROM payrolls p WHERE p.employee_id = :employeeId AND " +
                    "EXTRACT(YEAR FROM p.generated_at) = :year AND " +
                    "EXTRACT(MONTH FROM p.generated_at) = :month")
    Optional<Payroll> findByEmployeeIdAndYearAndMonth(
            @Param("employeeId") Long employeeId,
            @Param("year") int year,
            @Param("month") int month);

    List<Payroll> findByMonthBetween(YearMonth start, YearMonth end);

    double sumBonusesByEmployeeAndMonth(Long employeeId, YearMonth month);

    double sumDeductionsByEmployeeAndMonth(Long employeeId, YearMonth month);


    List<Payroll> findByMonthAndEmployeeDepartmentIdIn(String month, List<Long> departmentIds);
}