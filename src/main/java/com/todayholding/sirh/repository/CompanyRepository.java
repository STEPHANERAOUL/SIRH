package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    // Trouver l'entreprise active
    Optional<Company> findByIsActiveTrue();

    // Trouver une entreprise par son code
    Optional<Company> findByCode(String code);

    // Trouver une entreprise par son numéro d'immatriculation
    Optional<Company> findByRegistrationNumber(String registrationNumber);

    // Trouver une entreprise par son numéro de TVA
    Optional<Company> findByVatNumber(String vatNumber);

    // Désactiver toutes les entreprises
    @Transactional
    @Modifying
    @Query("UPDATE Company c SET c.isActive = false")
    void deactivateAllCompanies();

    // Désactiver toutes les entreprises sauf une
    @Transactional
    @Modifying
    @Query("UPDATE Company c SET c.isActive = false WHERE c.id != :excludeId")
    void deactivateAllCompaniesExcept(@Param("excludeId") Long excludeId);
}