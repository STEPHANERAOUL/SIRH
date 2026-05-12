package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.PayrollTax;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des taxes de paie.
 */
@Repository
public interface PayrollTaxRepository extends JpaRepository<PayrollTax, Long> {

    Optional<PayrollTax> findByName(String name);

    List<PayrollTax> findByIsActiveTrue();

    List<PayrollTax> findByCountryCodeAndIsActiveTrue(String countryCode);

    List<PayrollTax> findByTypeAndIsActiveTrue(String type);

    @Query("SELECT pt FROM PayrollTax pt WHERE pt.countryCode = :countryCode AND pt.type = :type AND pt.isActive = true")
    List<PayrollTax> findByCountryCodeAndTypeAndIsActiveTrue(
            @Param("countryCode") String countryCode,
            @Param("type") String type);

    @Query("SELECT pt FROM PayrollTax pt WHERE pt.isEmployerContribution = :isEmployerContribution AND pt.isActive = true")
    List<PayrollTax> findByIsEmployerContributionAndIsActiveTrue(@Param("isEmployerContribution") boolean isEmployerContribution);

    @Query("SELECT pt FROM PayrollTax pt WHERE pt.name LIKE %:query%")
    List<PayrollTax> searchPayrollTaxes(@Param("query") String query);
}
