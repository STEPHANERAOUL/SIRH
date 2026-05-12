package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {

    // Trouver les contrats par employé
    List<Contract> findByEmployeeId(Long employeeId);

    // Trouver les contrats par employé avec pagination
    Page<Contract> findByEmployeeId(Long employeeId, Pageable pageable);

    // Trouver les contrats par employé, triés par date de début (décroissant)
    List<Contract> findByEmployeeIdOrderByStartDateDesc(Long employeeId);

    // Trouver les contrats par statut
    List<Contract> findByStatus(String status);

    // Trouver les contrats par type
    List<Contract> findByType(String type);

    // Trouver les contrats par département
    @Query("SELECT c FROM Contract c WHERE c.department.id = :departmentId")
    List<Contract> findByDepartmentId(@Param("departmentId") Long departmentId);

    // Trouver les contrats expirant dans une période
    @Query("SELECT c FROM Contract c WHERE c.endDate BETWEEN :startDate AND :endDate")
    List<Contract> findExpiringContracts(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Trouver les contrats actifs
    @Query("SELECT c FROM Contract c WHERE c.status = 'ACTIF' AND c.endDate >= CURRENT_DATE")
    List<Contract> findActiveContracts();

    // Trouver les contrats par employé et statut
    List<Contract> findByEmployeeIdAndStatus(Long employeeId, String status);

    // Trouver les contrats par employé et type
    List<Contract> findByEmployeeIdAndType(Long employeeId, String type);

    // Trouver les contrats par employé, type et statut
    List<Contract> findByEmployeeIdAndTypeAndStatus(Long employeeId, String type, String status);

    // Trouver les contrats expirés
    @Query("SELECT c FROM Contract c WHERE c.endDate < CURRENT_DATE AND c.status != 'EXPIRE'")
    List<Contract> findExpiredContracts();

    // Trouver les contrats par date de début
    List<Contract> findByStartDate(LocalDate startDate);

    // Trouver les contrats par date de fin
    List<Contract> findByEndDate(LocalDate endDate);

    // Compter les contrats par statut
    @Query("SELECT c.status, COUNT(c) as count FROM Contract c GROUP BY c.status")
    List<Object[]> countContractsByStatus();

    // Compter les contrats par type
    @Query("SELECT c.type, COUNT(c) as count FROM Contract c GROUP BY c.type")
    List<Object[]> countContractsByType();

    // Trouver les contrats avec pagination et filtres
    @Query("SELECT c FROM Contract c WHERE " +
            "(:employeeId IS NULL OR c.employeeId = :employeeId) AND " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:type IS NULL OR c.type = :type) AND " +
            "(:departmentId IS NULL OR c.department.id = :departmentId)")
    Page<Contract> findByFilters(
            @Param("employeeId") Long employeeId,
            @Param("status") String status,
            @Param("type") String type,
            @Param("departmentId") Long departmentId,
            Pageable pageable);

    // Trouver le contrat actuel d'un employé
    @Query("SELECT c FROM Contract c WHERE c.employeeId = :employeeId AND c.status = 'ACTIF' AND c.endDate >= CURRENT_DATE ORDER BY c.startDate DESC")
    Optional<Contract> findCurrentContractByEmployeeId(@Param("employeeId") Long employeeId);

    List<Contract> findInvalidContracts();



    Optional<Contract> findActiveContractByEmployeeAndMonth(Long employeeId, YearMonth month);

    long countByStatus(String actif);
}