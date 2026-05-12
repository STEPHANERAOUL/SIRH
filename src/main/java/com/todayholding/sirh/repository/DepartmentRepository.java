package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Department;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des départements.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    Optional<Department> findByCostCenter(String costCenter);

    List<Department> findByParentId(Long parentId);

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL")
    List<Department> findRootDepartments();

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL AND d.isActive = true")
    List<Department> findActiveRootDepartments();

    @Query("SELECT d FROM Department d WHERE d.isActive = true")
    List<Department> findAllActive();

    @Query("SELECT d FROM Department d WHERE d.status = :status")
    List<Department> findByStatus(@Param("status") Department.DepartmentStatus status);

    @Query("SELECT d FROM Department d WHERE d.headOfDepartment.id = :userId")
    List<Department> findByHeadOfDepartmentId(@Param("userId") Long userId);

    @Query("SELECT d FROM Department d WHERE d.isActive = true AND d.parent.id = :parentId")
    List<Department> findActiveByParentId(@Param("parentId") Long parentId);

    @Query("SELECT d FROM Department d WHERE d.isActive = true AND " +
            "(:name IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(CONCAT('%', :name, '%')))")
    List<Department> searchDepartments(@Param("name") String name);

    @EntityGraph(attributePaths = {"parent", "subDepartments", "headOfDepartment"})
    Optional<Department> findWithParentAndSubDepartmentsById(Long id);

    @EntityGraph(attributePaths = {"parent", "headOfDepartment"})
    List<Department> findAllWithParentAndHead();

    @Query("SELECT d FROM Department d WHERE d.parent IS NULL AND d.isActive = true ORDER BY d.name")
    List<Department> findRootDepartmentsOrdered();

    @Query("SELECT d FROM Department d WHERE d.isActive = true ORDER BY d.parent.id, d.name")
    List<Department> findAllActiveOrdered();

    @Query(nativeQuery = true,
            value = "WITH RECURSIVE dept_tree AS (" +
                    "SELECT id, name, parent_id, 0 AS level FROM departments WHERE parent_id IS NULL AND is_active = true " +
                    "UNION ALL " +
                    "SELECT d.id, d.name, d.parent_id, dt.level + 1 " +
                    "FROM departments d JOIN dept_tree dt ON d.parent_id = dt.id WHERE d.is_active = true" +
                    ") SELECT * FROM dept_tree ORDER BY level, name")
    List<Object[]> findDepartmentTree();

    @Query("SELECT COUNT(e) FROM Employee e WHERE e.department.id = :departmentId")
    long countEmployeesByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT COUNT(c) FROM Contract c WHERE c.employee.department.id = :departmentId AND c.isActive = true")
    long countActiveContractsByDepartmentId(@Param("departmentId") Long departmentId);
}