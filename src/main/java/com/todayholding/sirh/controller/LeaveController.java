package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.LeaveApprovalRequest;
import com.todayholding.sirh.dto.request.LeaveRequest;
import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@Tag(name = "Congés", description = "Endpoints pour la gestion des congés")
public class LeaveController {
    @Autowired
    private LeaveService leaveService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer une demande de congé", description = "Crée une nouvelle demande de congé pour l'employé connecté")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') " +
            "or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<LeaveResponse>> createLeave(
            @Valid @RequestBody LeaveRequest leaveRequest,
            @RequestParam(required = false) List<MultipartFile> attachments,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            LeaveResponse leaveResponse = leaveService.createLeave(leaveRequest, attachments, username);

            auditLogService.logAction(
                    username,
                    "CREATE_LEAVE",
                    "Leave",
                    leaveResponse.getId(),
                    null,
                    "Demande de congé créée: " + leaveResponse.getId() + " pour l'employé " + leaveResponse.getEmployeeMatricule(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demande de congé créée avec succès", leaveResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de la demande de congé: " + e.getMessage(), "LEAVE_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister toutes les demandes de congé", description = "Récupère la liste de toutes les demandes de congé avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getAllLeaves(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getAllLeaves(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_LEAVES",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des demandes de congé récupérée avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé: " + e.getMessage(), "LEAVE_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer une demande de congé par ID", description = "Récupère les détails d'une demande de congé spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return leaveService.getLeaveById(id)
                    .map(leave -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_LEAVE",
                                "Leave",
                                leave.getId(),
                                null,
                                "Demande de congé consultée: " + leave.getId(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Demande de congé trouvée", leave));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de la demande de congé: " + e.getMessage(), "LEAVE_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé de l'employé connecté", description = "Récupère les demandes de congé de l'employé actuellement connecté")
    @GetMapping("/me")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getMyLeaves(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByCurrentUser(username, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_MY_LEAVES",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé de l'utilisateur connecté récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Vos demandes de congé récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de vos demandes de congé: " + e.getMessage(), "MY_LEAVES_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé par statut", description = "Récupère les demandes de congé ayant un statut spécifique")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getLeavesByStatus(
            @PathVariable String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByStatus(status, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVES_BY_STATUS",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé avec le statut " + status + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé par statut récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé par statut: " + e.getMessage(), "LEAVES_BY_STATUS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé en attente d'approbation", description = "Récupère les demandes de congé en attente d'approbation pour l'utilisateur connecté")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getPendingLeaves(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getPendingLeaves(username, pageable);

            auditLogService.logAction(
                    username,
                    "VIEW_PENDING_LEAVES",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé en attente d'approbation récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé en attente récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé en attente: " + e.getMessage(), "PENDING_LEAVES_FAILED")
            );
        }
    }

    @Operation(summary = "Approuver une demande de congé", description = "Approuve une demande de congé")
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<LeaveResponse>> approveLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveApprovalRequest approvalRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            LeaveResponse leaveResponse = leaveService.approveLeave(id, username, approvalRequest.getComments());

            auditLogService.logAction(
                    username,
                    "APPROVE_LEAVE",
                    "Leave",
                    leaveResponse.getId(),
                    null,
                    "Demande de congé approuvée: " + leaveResponse.getId() + " avec commentaire: " + approvalRequest.getComments(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demande de congé approuvée avec succès", leaveResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'approbation de la demande de congé: " + e.getMessage(), "LEAVE_APPROVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Rejeter une demande de congé", description = "Rejette une demande de congé")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<LeaveResponse>> rejectLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveApprovalRequest approvalRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            LeaveResponse leaveResponse = leaveService.rejectLeave(id, username, approvalRequest.getComments());

            auditLogService.logAction(
                    username,
                    "REJECT_LEAVE",
                    "Leave",
                    leaveResponse.getId(),
                    null,
                    "Demande de congé rejetée: " + leaveResponse.getId() + " avec commentaire: " + approvalRequest.getComments(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demande de congé rejetée avec succès", leaveResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors du rejet de la demande de congé: " + e.getMessage(), "LEAVE_REJECTION_FAILED")
            );
        }
    }

    @Operation(summary = "Annuler une demande de congé", description = "Annule une demande de congé (uniquement pour l'employé propriétaire)")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<LeaveResponse>> cancelLeave(
            @PathVariable Long id,
            @RequestParam String comments,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            LeaveResponse leaveResponse = leaveService.cancelLeave(id, username, comments);

            auditLogService.logAction(
                    username,
                    "CANCEL_LEAVE",
                    "Leave",
                    leaveResponse.getId(),
                    null,
                    "Demande de congé annulée: " + leaveResponse.getId() + " avec commentaire: " + comments,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demande de congé annulée avec succès", leaveResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'annulation de la demande de congé: " + e.getMessage(), "LEAVE_CANCELLATION_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé par employé", description = "Récupère les demandes de congé pour un employé spécifique")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getLeavesByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByEmployee(employeeId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVES_BY_EMPLOYEE",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé pour l'employé " + employeeId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé de l'employé récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé de l'employé: " + e.getMessage(), "LEAVES_BY_EMPLOYEE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé par département", description = "Récupère les demandes de congé pour un département spécifique")
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getLeavesByDepartment(
            @PathVariable Long departmentId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByDepartment(departmentId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVES_BY_DEPARTMENT",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé pour le département " + departmentId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé du département récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé du département: " + e.getMessage(), "LEAVES_BY_DEPARTMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé par type", description = "Récupère les demandes de congé par type de congé")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getLeavesByType(
            @PathVariable String type,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByType(type, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVES_BY_TYPE",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé de type " + type + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé par type récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé par type: " + e.getMessage(), "LEAVES_BY_TYPE_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les demandes de congé par période", description = "Récupère les demandes de congé pour une période spécifique")
    @GetMapping("/period")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<LeaveSummaryResponse>>> getLeavesByPeriod(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<LeaveSummaryResponse> leaves = leaveService.getLeavesByPeriod(startDate, endDate, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVES_BY_PERIOD",
                    "Leave",
                    null,
                    null,
                    "Liste des demandes de congé entre " + startDate + " et " + endDate + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Demandes de congé par période récupérées avec succès", leaves));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des demandes de congé par période: " + e.getMessage(), "LEAVES_BY_PERIOD_FAILED")
            );
        }
    }
}