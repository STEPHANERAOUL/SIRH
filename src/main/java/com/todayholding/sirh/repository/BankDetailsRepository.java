package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.BankDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankDetailsRepository extends JpaRepository<BankDetails, Long> {

    // Trouver les coordonnées bancaires par employé
    List<BankDetails> findByEmployeeId(Long employeeId);

    // Trouver les coordonnées bancaires principales d'un employé
    Optional<BankDetails> findByEmployeeIdAndIsPrimaryTrue(Long employeeId);

    // Trouver les coordonnées bancaires actives
    List<BankDetails> findByIsActiveTrue();

    // Trouver les coordonnées bancaires par type de compte
    List<BankDetails> findByAccountType(String accountType);

    // Trouver les coordonnées bancaires par pays
    List<BankDetails> findByCountryCode(String countryCode);

    // Trouver les coordonnées bancaires par devise
    List<BankDetails> findByCurrency(String currency);

    // Désactiver toutes les coordonnées bancaires principales d'un employé sauf une
    @Transactional
    @Modifying
    @Query("UPDATE BankDetails b SET b.isPrimary = false WHERE b.employeeId = :employeeId AND b.id != :excludeId")
    void setAllNonPrimaryForEmployee(@Param("employeeId") Long employeeId, @Param("excludeId") Long excludeId);

    // Désactiver toutes les coordonnées bancaires principales d'un employé
    @Transactional
    @Modifying
    @Query("UPDATE BankDetails b SET b.isPrimary = false WHERE b.employeeId = :employeeId")
    void setAllNonPrimaryForEmployee(@Param("employeeId") Long employeeId);

    // Compter les coordonnées bancaires par employé
    long countByEmployeeId(Long employeeId);

    // Vérifier si une coordonnée bancaire est principale pour un employé
    boolean existsByEmployeeIdAndIsPrimaryTrue(Long employeeId);
}