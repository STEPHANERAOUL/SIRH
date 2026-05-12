package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.ReferenceDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reference-data")
@Tag(name = "Données de Référence", description = "Endpoints pour la gestion des données de référence (pays, villes, postes, etc.)")
public class ReferenceDataController {

    @Autowired
    private ReferenceDataService referenceDataService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Récupérer la liste des pays", description = "Retourne la liste des pays disponibles")
    @GetMapping("/countries")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCountries(HttpServletRequest request) {
        try {
            List<Map<String, Object>> countries = referenceDataService.getCountries();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_COUNTRIES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des pays récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des pays récupérée avec succès", countries));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des pays: " + e.getMessage(), "COUNTRIES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des villes par pays", description = "Retourne la liste des villes pour un pays spécifique")
    @GetMapping("/cities")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCitiesByCountry(
            @RequestParam String countryCode,
            HttpServletRequest request) {
        try {
            List<Map<String, Object>> cities = referenceDataService.getCitiesByCountry(countryCode);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CITIES_BY_COUNTRY",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des villes pour le pays " + countryCode + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Liste des villes pour le pays " + countryCode + " récupérée avec succès",
                    cities
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des villes: " + e.getMessage(), "CITIES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des postes", description = "Retourne la liste des postes disponibles")
    @GetMapping("/positions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getPositions(HttpServletRequest request) {
        try {
            List<String> positions = referenceDataService.getPositions();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_POSITIONS",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des postes récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des postes récupérée avec succès", positions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des postes: " + e.getMessage(), "POSITIONS_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des services", description = "Retourne la liste des services disponibles")
    @GetMapping("/services")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getServices(HttpServletRequest request) {
        try {
            List<String> services = referenceDataService.getServices();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_SERVICES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des services récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des services récupérée avec succès", services));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des services: " + e.getMessage(), "SERVICES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des directions", description = "Retourne la liste des directions disponibles")
    @GetMapping("/directions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getDirections(HttpServletRequest request) {
        try {
            List<String> directions = referenceDataService.getDirections();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_DIRECTIONS",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des directions récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des directions récupérée avec succès", directions));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des directions: " + e.getMessage(), "DIRECTIONS_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des types de contrats", description = "Retourne la liste des types de contrats disponibles")
    @GetMapping("/contract-types")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getContractTypes(HttpServletRequest request) {
        try {
            List<String> contractTypes = referenceDataService.getContractTypes();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CONTRACT_TYPES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des types de contrats récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des types de contrats récupérée avec succès", contractTypes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des types de contrats: " + e.getMessage(), "CONTRACT_TYPES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des statuts de contrats", description = "Retourne la liste des statuts de contrats disponibles")
    @GetMapping("/contract-statuses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getContractStatuses(HttpServletRequest request) {
        try {
            List<String> contractStatuses = referenceDataService.getContractStatuses();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CONTRACT_STATUSES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des statuts de contrats récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des statuts de contrats récupérée avec succès", contractStatuses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statuts de contrats: " + e.getMessage(), "CONTRACT_STATUSES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des types de congés", description = "Retourne la liste des types de congés disponibles")
    @GetMapping("/leave-types")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getLeaveTypes(HttpServletRequest request) {
        try {
            List<String> leaveTypes = referenceDataService.getLeaveTypes();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_TYPES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des types de congés récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des types de congés récupérée avec succès", leaveTypes));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des types de congés: " + e.getMessage(), "LEAVE_TYPES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des statuts de congés", description = "Retourne la liste des statuts de congés disponibles")
    @GetMapping("/leave-statuses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getLeaveStatuses(HttpServletRequest request) {
        try {
            List<String> leaveStatuses = referenceDataService.getLeaveStatuses();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_LEAVE_STATUSES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des statuts de congés récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des statuts de congés récupérée avec succès", leaveStatuses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statuts de congés: " + e.getMessage(), "LEAVE_STATUSES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des statuts d'employés", description = "Retourne la liste des statuts d'employés disponibles")
    @GetMapping("/employee-statuses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getEmployeeStatuses(HttpServletRequest request) {
        try {
            List<String> employeeStatuses = referenceDataService.getEmployeeStatuses();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_EMPLOYEE_STATUSES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des statuts d'employés récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des statuts d'employés récupérée avec succès", employeeStatuses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statuts d'employés: " + e.getMessage(), "EMPLOYEE_STATUSES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des devises", description = "Retourne la liste des devises disponibles")
    @GetMapping("/currencies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getCurrencies(HttpServletRequest request) {
        try {
            List<Map<String, Object>> currencies = referenceDataService.getCurrencies();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_CURRENCIES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des devises récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des devises récupérée avec succès", currencies));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des devises: " + e.getMessage(), "CURRENCIES_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des groupes sanguins", description = "Retourne la liste des groupes sanguins disponibles")
    @GetMapping("/blood-groups")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getBloodGroups(HttpServletRequest request) {
        try {
            List<String> bloodGroups = referenceDataService.getBloodGroups();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_BLOOD_GROUPS",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des groupes sanguins récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des groupes sanguins récupérée avec succès", bloodGroups));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des groupes sanguins: " + e.getMessage(), "BLOOD_GROUPS_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer la liste des statuts maritaux", description = "Retourne la liste des statuts maritaux disponibles")
    @GetMapping("/marital-statuses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_GENERAL', 'ADMIN', 'DRH', 'RH', 'PERSONNEL_MANAGER', 'EMPLOYE')")
    public ResponseEntity<ApiResponse<List<String>>> getMaritalStatuses(HttpServletRequest request) {
        try {
            List<String> maritalStatuses = referenceDataService.getMaritalStatuses();

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "VIEW_MARITAL_STATUSES",
                    "ReferenceData",
                    null,
                    null,
                    "Liste des statuts maritaux récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des statuts maritaux récupérée avec succès", maritalStatuses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statuts maritaux: " + e.getMessage(), "MARITAL_STATUSES_RETRIEVAL_FAILED")
            );
        }
    }
}
