package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.ExternalApiRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.ExternalApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/external")
@Tag(name = "API Externes", description = "Endpoints pour les intégrations avec des API externes (ERP, Banques, etc.)")
public class ExternalApiController {

    @Autowired
    private ExternalApiService externalApiService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Appeler une API externe (ERP)", description = "Effectue un appel à une API externe (ex: ERP) pour synchroniser ou récupérer des données")
    @PostMapping("/erp")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callErpApi(
            @Valid @RequestBody ExternalApiRequest request,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> response = externalApiService.callErpApi(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "CALL_ERP_API",
                    "ExternalApi",
                    null,
                    null,
                    "Appel à l'API ERP: " + request.getEndpoint() +
                            " avec méthode: " + request.getMethod() +
                            (request.getData() != null ? " et données: " + request.getData().toString() : ""),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Appel à l'API ERP effectué avec succès",
                    response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'appel à l'API ERP: " + e.getMessage(), "ERP_API_CALL_FAILED")
            );
        }
    }

    @Operation(summary = "Appeler une API bancaire", description = "Effectue un appel à une API bancaire pour les virements ou vérifications")
    @PostMapping("/bank")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callBankApi(
            @Valid @RequestBody ExternalApiRequest request,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> response = externalApiService.callBankApi(request);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "CALL_BANK_API",
                    "ExternalApi",
                    null,
                    null,
                    "Appel à l'API bancaire: " + request.getEndpoint() +
                            " avec méthode: " + request.getMethod(),
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Appel à l'API bancaire effectué avec succès",
                    response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de l'appel à l'API bancaire: " + e.getMessage(), "BANK_API_CALL_FAILED")
            );
        }
    }

    @Operation(summary = "Synchroniser les employés avec un ERP", description = "Synchronise les employés avec un système ERP externe")
    @PostMapping("/sync/employees")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncEmployeesWithErp(
            @RequestParam(required = false, defaultValue = "false") boolean fullSync,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = externalApiService.syncEmployeesWithErp(fullSync);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SYNC_EMPLOYEES_WITH_ERP",
                    "ExternalApi",
                    null,
                    null,
                    "Synchronisation des employés avec l'ERP effectuée (synchronisation complète: " + fullSync + ")",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Synchronisation des employés avec l'ERP effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la synchronisation des employés avec l'ERP: " + e.getMessage(), "EMPLOYEES_SYNC_FAILED")
            );
        }
    }

    @Operation(summary = "Synchroniser les paies avec un ERP", description = "Synchronise les bulletins de paie avec un système ERP externe")
    @PostMapping("/sync/payrolls")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncPayrollsWithErp(
            @RequestParam String month,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = externalApiService.syncPayrollsWithErp(month);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SYNC_PAYROLLS_WITH_ERP",
                    "ExternalApi",
                    null,
                    null,
                    "Synchronisation des paies avec l'ERP pour le mois " + month + " effectuée",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Synchronisation des paies avec l'ERP effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la synchronisation des paies avec l'ERP: " + e.getMessage(), "PAYROLLS_SYNC_FAILED")
            );
        }
    }

    @Operation(summary = "Synchroniser les congés avec un ERP", description = "Synchronise les demandes de congé avec un système ERP externe")
    @PostMapping("/sync/leaves")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncLeavesWithErp(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = externalApiService.syncLeavesWithErp(startDate, endDate);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "SYNC_LEAVES_WITH_ERP",
                    "ExternalApi",
                    null,
                    null,
                    "Synchronisation des congés avec l'ERP pour la période " +
                            (startDate != null ? startDate : "début") + " à " +
                            (endDate != null ? endDate : "fin") + " effectuée",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Synchronisation des congés avec l'ERP effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la synchronisation des congés avec l'ERP: " + e.getMessage(), "LEAVES_SYNC_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la connectivité avec une API externe", description = "Vérifie si une API externe est accessible")
    @GetMapping("/check-connectivity")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkExternalApiConnectivity(
            @RequestParam String apiName,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = externalApiService.checkExternalApiConnectivity(apiName);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "CHECK_EXTERNAL_API_CONNECTIVITY",
                    "ExternalApi",
                    null,
                    null,
                    "Vérification de la connectivité avec l'API " + apiName + " effectuée",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Vérification de la connectivité avec l'API " + apiName + " effectuée avec succès",
                    result
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la connectivité avec l'API " + apiName + ": " + e.getMessage(), "API_CONNECTIVITY_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les logs des appels aux API externes", description = "Récupère les logs des appels aux API externes")
    @GetMapping("/logs")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getExternalApiLogs(
            @RequestParam(required = false) String apiName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            HttpServletRequest httpRequest) {
        try {
            List<Map<String, Object>> logs = externalApiService.getExternalApiLogs(apiName, status, page, size);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_EXTERNAL_API_LOGS",
                    "ExternalApi",
                    null,
                    null,
                    "Logs des appels aux API externes récupérés (API: " + apiName +
                            ", statut: " + status + ")",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Logs des appels aux API externes récupérés avec succès",
                    logs
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des logs des API externes: " + e.getMessage(), "EXTERNAL_API_LOGS_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les statistiques des appels aux API externes", description = "Récupère les statistiques sur les appels aux API externes")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExternalApiStats(
            @RequestParam(required = false) String apiName,
            @RequestParam(required = false) String period,
            HttpServletRequest httpRequest) {
        try {
            Map<String, Object> stats = externalApiService.getExternalApiStats(apiName, period);

            auditLogService.logAction(
                    httpRequest.getUserPrincipal().getName(),
                    "VIEW_EXTERNAL_API_STATS",
                    "ExternalApi",
                    null,
                    null,
                    "Statistiques des appels aux API externes récupérées (API: " + apiName +
                            ", période: " + period + ")",
                    httpRequest
            );

            return ResponseEntity.ok(ApiResponse.success(
                    "Statistiques des appels aux API externes récupérées avec succès",
                    stats
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des statistiques des API externes: " + e.getMessage(), "EXTERNAL_API_STATS_FAILED")
            );
        }
    }
}