package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.LeavePolicy;
import com.todayholding.sirh.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des politiques de congés.
 */
@Repository
public interface LeavePolicyRepository extends JpaRepository<LeavePolicy, Long> {

    Optional<LeavePolicy> findByName(String name);

    Optional<LeavePolicy> findByLeaveTypeAndIsActiveTrue(LeaveType leaveType);

    List<LeavePolicy> findByIsActiveTrue();

    List<LeavePolicy> findByLeaveType(LeaveType leaveType);

    @Query("SELECT lp FROM LeavePolicy lp WHERE lp.applicableToDepartmentId = :departmentId AND lp.isActive = true")
    List<LeavePolicy> findByApplicableToDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT lp FROM LeavePolicy lp WHERE lp.applicableToPosition = :position AND lp.isActive = true")
    List<LeavePolicy> findByApplicableToPosition(@Param("position") String position);

    @Query("SELECT lp FROM LeavePolicy lp WHERE " +
            "(:leaveType IS NULL OR lp.leaveType = :leaveType) AND " +
            "(:departmentId IS NULL OR lp.applicableToDepartmentId = :departmentId) AND " +
            "(:position IS NULL OR lp.applicableToPosition = :position) AND " +
            "lp.isActive = true")
    List<LeavePolicy> findApplicablePolicies(
            @Param("leaveType") LeaveType leaveType,
            @Param("departmentId") Long departmentId,
            @Param("position") String position);

    @Query("SELECT lp FROM LeavePolicy lp WHERE lp.effectiveFrom <= :date AND lp.effectiveTo >= :date AND lp.isActive = true")
    List<LeavePolicy> findEffectiveOnDate(@Param("date") LocalDate date);

    @Query("SELECT lp FROM LeavePolicy lp WHERE lp.isActive = true AND lp.accrualFrequency = :frequency")
    List<LeavePolicy> findByAccrualFrequency(@Param("frequency") String frequency);

    Optional<LeavePolicy> findByType(String leaveType);
}