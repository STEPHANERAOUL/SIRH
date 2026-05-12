package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.BulkEmployeeRequest;
import com.todayholding.sirh.dto.request.EmployeeRequest;
import com.todayholding.sirh.dto.response.*;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employés", description = "Endpoints pour la gestion des employés")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Créer un nouvel employé", description = "Crée un nouvel employé dans le système")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest employeeRequest,
            HttpServletRequest request) {
        try {
            EmployeeResponse employeeResponse = employeeService.createEmployee(employeeRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "CREATE_EMPLOYEE",
                    "Employee",
                    employeeResponse.getId(),
                    null,
                    "Employé créé: " + employeeResponse.getMatricule() + " - " + employeeResponse.getFirstName() + " " + employeeResponse.getLastName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employé créé avec succès", employeeResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la création de l'employé: " + e.getMessage(), "EMPLOYEE_CREATION_FAILED")
            );
        }
    }

    @Operation(summary = "Importer des employés en masse", description = "Importe plusieurs employés depuis un fichier Excel")
    @PostMapping("/import")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> importEmployees(
            @Valid BulkEmployeeRequest bulkRequest,
            HttpServletRequest request) {
        try {
            List<EmployeeResponse> employees = employeeService.importEmployeesFromExcel(
                    bulkRequest.getFile(),
                    bulkRequest.getDefaultRoles(),
                    bulkRequest.getDefaultDirection(),
                    bulkRequest.getDefaultService(),
                    bulkRequest.getDefaultPosition(),
                    bulkRequest.getDefaultDepartmentId()
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "BULK_IMPORT_EMPLOYEES",
                    "Employee",
                    null,
                    null,
                    "Import de " + employees.size() + " employés depuis un fichier Excel",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    employees.size() + " employés importés avec succès",
                    employees
            ));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la lecture du fichier: " + e.getMessage(), "FILE_READ_ERROR")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'import des employés: " + e.getMessage(), "EMPLOYEE_IMPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les employés", description = "Récupère la liste de tous les employés avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<EmployeeSummaryResponse>>> getAllEmployees(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "createdAt,desc") String[] sort,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<EmployeeSummaryResponse> employees = employeeService.getAllEmployees(pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_EMPLOYEES",
                    "Employee",
                    null,
                    null,
                    "Liste des employés récupérée (page " + page + ", taille " + size + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des employés récupérée avec succès", employees));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des employés: " + e.getMessage(), "EMPLOYEE_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un employé par ID", description = "Récupère les détails d'un employé spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return employeeService.getEmployeeById(id)
                    .map(employee -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_EMPLOYEE",
                                "Employee",
                                employee.getId(),
                                null,
                                "Employé consulté: " + employee.getMatricule(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Employé trouvé", employee));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'employé: " + e.getMessage(), "EMPLOYEE_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un employé par matricule", description = "Récupère les détails d'un employé par son matricule")
    @GetMapping("/matricule/{matricule}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeByMatricule(@PathVariable String matricule, HttpServletRequest request) {
        try {
            return employeeService.getEmployeeByMatricule(matricule)
                    .map(employee -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_EMPLOYEE_BY_MATRICULE",
                                "Employee",
                                employee.getId(),
                                null,
                                "Employé consulté: " + employee.getMatricule(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Employé trouvé", employee));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération de l'employé: " + e.getMessage(), "EMPLOYEE_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Mettre à jour un employé", description = "Met à jour les informations d'un employé existant")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest employeeRequest,
            HttpServletRequest request) {
        try {
            EmployeeResponse employeeResponse = employeeService.updateEmployee(id, employeeRequest);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "UPDATE_EMPLOYEE",
                    "Employee",
                    employeeResponse.getId(),
                    null,
                    "Employé mis à jour: " + employeeResponse.getMatricule(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employé mis à jour avec succès", employeeResponse));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la mise à jour de l'employé: " + e.getMessage(), "EMPLOYEE_UPDATE_FAILED")
            );
        }
    }

    @Operation(summary = "Supprimer un employé", description = "Supprime un employé du système")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id, HttpServletRequest request) {
        try {
            employeeService.deleteEmployee(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_EMPLOYEE",
                    "Employee",
                    id,
                    null,
                    "Employé supprimé avec l'ID: " + id,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employé supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression de l'employé: " + e.getMessage(), "EMPLOYEE_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Rechercher des employés", description = "Recherche des employés par nom, matricule, service, etc.")
    @GetMapping("/search")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<EmployeeSummaryResponse>>> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<EmployeeSummaryResponse> employees = employeeService.searchEmployees(
                    name, matricule, service, departmentId, status, pageable
            );

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "SEARCH_EMPLOYEES",
                    "Employee",
                    null,
                    null,
                    "Recherche d'employés avec les critères: name=" + name + ", matricule=" + matricule +
                            ", service=" + service + ", departmentId=" + departmentId + ", status=" + status,
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Résultats de recherche", employees));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la recherche d'employés: " + e.getMessage(), "EMPLOYEE_SEARCH_FAILED")
            );
        }
    }

    @Operation(summary = "Exporter les employés en Excel", description = "Exporte la liste des employés au format Excel")
    @GetMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<byte[]> exportEmployeesToExcel(
            @RequestParam(required = false) List<Long> employeeIds,
            HttpServletRequest request) {
        try {
            byte[] excelData = employeeService.exportEmployeesToExcel(employeeIds);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("employees", "employees.xlsx");

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "EXPORT_EMPLOYEES",
                    "Employee",
                    null,
                    null,
                    "Export de " + (employeeIds != null ? employeeIds.size() : "tous") + " employés en Excel",
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new byte[0] // Retourne un tableau vide en cas d'erreur
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des employés", description = "Récupère les statistiques sur les employés (par département, poste, statut, etc.)")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<EmployeeStatsResponse>> getEmployeeStats(HttpServletRequest request) {
        try {
            EmployeeStatsResponse stats = employeeService.getEmployeeStats();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_STATS",
                    "Employee",
                    null,
                    null,
                    "Statistiques des employés consultées",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Statistiques des employés récupérées avec succès", stats));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques: " + e.getMessage(), "EMPLOYEE_STATS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les employés d'un département", description = "Récupère la liste des employés appartenant à un département spécifique")
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<Page<EmployeeSummaryResponse>>> getEmployeesByDepartment(
            @PathVariable Long departmentId,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<EmployeeSummaryResponse> employees = employeeService.getEmployeesByDepartment(departmentId, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEES_BY_DEPARTMENT",
                    "Employee",
                    null,
                    null,
                    "Liste des employés du département " + departmentId + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employés du département récupérés avec succès", employees));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des employés du département: " + e.getMessage(), "EMPLOYEE_BY_DEPARTMENT_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les employés par statut", description = "Récupère la liste des employés ayant un statut spécifique")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<Page<EmployeeSummaryResponse>>> getEmployeesByStatus(
            @PathVariable String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<EmployeeSummaryResponse> employees = employeeService.getEmployeesByStatus(status, pageable);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEES_BY_STATUS",
                    "Employee",
                    null,
                    null,
                    "Liste des employés avec le statut " + status + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employés par statut récupérés avec succès", employees));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des employés par statut: " + e.getMessage(), "EMPLOYEE_BY_STATUS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les employés récents", description = "Récupère la liste des employés récemment embauchés")
    @GetMapping("/recent")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<EmployeeSummaryResponse>>> getRecentEmployees(
            @RequestParam(required = false, defaultValue = "5") int limit,
            HttpServletRequest request) {
        try {
            List<EmployeeSummaryResponse> employees = employeeService.getRecentEmployees(limit);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_RECENT_EMPLOYEES",
                    "Employee",
                    null,
                    null,
                    "Liste des " + limit + " employés récents récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Employés récents récupérés avec succès", employees));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des employés récents: " + e.getMessage(), "RECENT_EMPLOYEES_FAILED")
            );
        }
    }
}