package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Leave;
import com.todayholding.sirh.model.LeaveStatus;
import com.todayholding.sirh.model.LeaveType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des congés.
 */
@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployeeId(Long employeeId);

    List<Leave> findByStatus(LeaveStatus status);

    List<Leave> findByType(LeaveType type);

    @Query("SELECT l FROM Leave l WHERE l.employee.department.id = :departmentId")
    List<Leave> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId AND l.status = :status")
    List<Leave> findByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, @Param("status") LeaveStatus status);

    @Query("SELECT l FROM Leave l WHERE l.startDate BETWEEN :startDate AND :endDate")
    List<Leave> findByStartDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT l FROM Leave l WHERE l.startDate <= :endDate AND l.endDate >= :startDate")
    List<Leave> findOverlappingWithDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId AND l.startDate BETWEEN :startDate AND :endDate")
    List<Leave> findByEmployeeIdAndStartDateBetween(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT l FROM Leave l WHERE l.approver.id = :approverId AND l.status = :status")
    List<Leave> findByApproverIdAndStatus(@Param("approverId") Long approverId, @Param("status") LeaveStatus status);

    @Query("SELECT l FROM Leave l WHERE l.employee.department.id = :departmentId AND l.status = :status")
    List<Leave> findByDepartmentIdAndStatus(@Param("departmentId") Long departmentId, @Param("status") LeaveStatus status);

    @EntityGraph(attributePaths = {"employee", "employee.user", "employee.department", "approver"})
    Optional<Leave> findWithEmployeeAndApproverById(Long id);

    @EntityGraph(attributePaths = {"employee", "attachments"})
    Optional<Leave> findWithEmployeeAndAttachmentsById(Long id);

    @Modifying
    @Query("UPDATE Leave l SET l.status = :status, l.approver.id = :approverId, l.approvalDate = CURRENT_DATE, l.approvalComments = :comments WHERE l.id = :id")
    void updateStatusAndApprover(
            @Param("id") Long id,
            @Param("status") LeaveStatus status,
            @Param("approverId") Long approverId,
            @Param("comments") String comments);

    @Query("SELECT COUNT(l) FROM Leave l WHERE l.status = :status")
    long countByStatus(@Param("status") LeaveStatus status);

    @Query("SELECT COUNT(l) FROM Leave l WHERE l.employee.id = :employeeId AND l.status = :status")
    long countByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, @Param("status") LeaveStatus status);

    @Query("SELECT COUNT(l) FROM Leave l WHERE l.employee.department.id = :departmentId AND l.status = :status")
    long countByDepartmentIdAndStatus(@Param("departmentId") Long departmentId, @Param("status") LeaveStatus status);

    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId ORDER BY l.startDate DESC LIMIT 5")
    List<Leave> findTop5ByEmployeeIdOrderByStartDateDesc(@Param("employeeId") Long employeeId);

    @Query("SELECT l FROM Leave l ORDER BY l.startDate DESC LIMIT 5")
    List<Leave> findTop5ByOrderByStartDateDesc();

    @Query(nativeQuery = true,
            value = "SELECT * FROM leaves l WHERE l.status = 'EN_ATTENTE' AND l.start_date <= CURRENT_DATE + INTERVAL '3 days'")
    List<Leave> findPendingLeavesOlderThan3Days();

    @Query("SELECT l FROM Leave l WHERE l.type = :type AND l.employee.id = :employeeId AND l.status = 'APPROUVE' AND YEAR(l.startDate) = :year")
    List<Leave> findApprovedByTypeAndEmployeeIdAndYear(
            @Param("type") LeaveType type,
            @Param("employeeId") Long employeeId,
            @Param("year") int year);


    List<Leave> findApprovedLeavesByEmployeeAndTypeAndYear(
            Long employeeId, String leaveType, int year);

    List<Leave> findByStartDateBetweenAndTypeInAndStatusInAndEmployeeDepartmentIdIn(LocalDate start, LocalDate end, List<String> types, List<String> statuses, List<Long> departmentIds);
}