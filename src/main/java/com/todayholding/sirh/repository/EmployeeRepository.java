package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Trouver un employé par matricule
    Optional<Employee> findByMatricule(String matricule);

    // Trouver les employés par département
    List<Employee> findByDepartmentId(Long departmentId);

    // Trouver les employés par département avec pagination
    Page<Employee> findByDepartmentId(Long departmentId, Pageable pageable);

    // Trouver les employés par statut
    List<Employee> findByStatus(String status);

    // Trouver les employés par statut avec pagination
    Page<Employee> findByStatus(String status, Pageable pageable);

    // Trouver les employés par service
    List<Employee> findByService(String service);

    // Trouver les employés par direction
    List<Employee> findByDirection(String direction);

    // Trouver les employés par poste
    List<Employee> findByPosition(String position);

    // Trouver les employés par genre
    List<Employee> findByGender(String gender);

    // Trouver les employés par état civil
    List<Employee> findByMaritalStatus(String maritalStatus);

    // Trouver les employés par nationalité
    List<Employee> findByNationality(String nationality);

    // Trouver les employés par date d'embauche
    List<Employee> findByHireDate(LocalDate hireDate);

    // Trouver les employés embauchés entre deux dates
    List<Employee> findByHireDateBetween(LocalDate startDate, LocalDate endDate);

    // Trouver les employés par date de naissance
    List<Employee> findByDob(LocalDate dob);

    // Trouver les employés nés entre deux dates
    List<Employee> findByDobBetween(LocalDate startDate, LocalDate endDate);

    // Trouver les employés avec pagination
    Page<Employee> findAll(Pageable pageable);

    // Rechercher des employés par nom, matricule, service, etc.
    @Query("SELECT e FROM Employee e WHERE " +
            "(:name IS NULL OR e.firstName LIKE %:name% OR e.lastName LIKE %:name%) AND " +
            "(:matricule IS NULL OR e.matricule = :matricule) AND " +
            "(:service IS NULL OR e.service = :service) AND " +
            "(:departmentId IS NULL OR e.department.id = :departmentId) AND " +
            "(:status IS NULL OR e.status = :status)")
    Page<Employee> searchEmployees(
            @Param("name") String name,
            @Param("matricule") String matricule,
            @Param("service") String service,
            @Param("departmentId") Long departmentId,
            @Param("status") String status,
            Pageable pageable);

    // Compter les employés par département
    @Query("SELECT e.department.id, e.department.name, COUNT(e) as count FROM Employee e GROUP BY e.department.id, e.department.name")
    List<Object[]> countEmployeesByDepartment();

    // Compter les employés par statut
    @Query("SELECT e.status, COUNT(e) as count FROM Employee e GROUP BY e.status")
    List<Object[]> countEmployeesByStatus();

    // Compter les employés par poste
    @Query("SELECT e.position, COUNT(e) as count FROM Employee e GROUP BY e.position")
    List<Object[]> countEmployeesByPosition();

    // Trouver les employés sans département
    List<Employee> findByDepartmentIdIsNull();

    // Trouver les employés sans utilisateur associé
    @Query("SELECT e FROM Employee e WHERE e.user IS NULL")
    List<Employee> findEmployeesWithoutUser();

    // Trouver les employés récents
    @Query("SELECT e FROM Employee e ORDER BY e.hireDate DESC")
    List<Employee> findRecentEmployees(Pageable pageable);
    @Query(value = "SELECT nextval('matricule_seq')", nativeQuery = true)
    Long getNextMatriculeSequence();
    // Vérifier si un matricule existe
    boolean existsByMatricule(String matricule);

    Collection<Employee> searchEmployees(String name, String matricule, String service);

    long countByStatus(String actif);

    List<Employee> findByDepartmentIdIn(List<Long> departmentIds);
}