package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.LeaveAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour la gestion des pièces jointes aux congés.
 */
@Repository
public interface LeaveAttachmentRepository extends JpaRepository<LeaveAttachment, Long> {

    List<LeaveAttachment> findByLeaveId(Long leaveId);

    @Query("SELECT la FROM LeaveAttachment la WHERE la.leave.id = :leaveId")
    List<LeaveAttachment> findAllByLeaveId(@Param("leaveId") Long leaveId);

    @Query("SELECT la FROM LeaveAttachment la WHERE la.leave.id = :leaveId AND la.isRequired = true")
    List<LeaveAttachment> findRequiredByLeaveId(@Param("leaveId") Long leaveId);

    @Modifying
    @Query("DELETE FROM LeaveAttachment la WHERE la.leave.id = :leaveId")
    void deleteByLeaveId(@Param("leaveId") Long leaveId);

    @Modifying
    @Query("DELETE FROM LeaveAttachment la WHERE la.id IN :ids")
    void deleteByIdIn(@Param("ids") List<Long> ids);

    @Query("SELECT la FROM LeaveAttachment la WHERE la.leave.employee.id = :employeeId")
    List<LeaveAttachment> findByEmployeeId(@Param("employeeId") Long employeeId);
}