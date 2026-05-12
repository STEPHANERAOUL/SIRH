package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.PayrollTaxDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour la gestion des détails des taxes de paie.
 */
@Repository
public interface PayrollTaxDetailRepository extends JpaRepository<PayrollTaxDetail, Long> {

    List<PayrollTaxDetail> findByPayrollId(Long payrollId);

    @Modifying
    @Query("DELETE FROM PayrollTaxDetail ptd WHERE ptd.payroll.id = :payrollId")
    void deleteByPayrollId(@Param("payrollId") Long payrollId);

    @Query("SELECT ptd FROM PayrollTaxDetail ptd WHERE ptd.payroll.id = :payrollId ORDER BY ptd.tax.name")
    List<PayrollTaxDetail> findByPayrollIdOrderByTaxName(@Param("payrollId") Long payrollId);
}