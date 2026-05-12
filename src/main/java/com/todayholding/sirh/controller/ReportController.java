package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.request.ReportRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.ReportResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Rapports", description = "Endpoints pour la génération de rapports")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @Autowired
    private AuditLogService auditLogService;

    @Operation(summary = "Générer un rapport", description = "Génère un rapport personnalisé selon les critères spécifiés")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generateReport(
            @Valid @RequestBody ReportRequest reportRequest,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport généré: " + response.getReportName() + " (type: " + response.getReportType() + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport: " + e.getMessage(), "REPORT_GENERATION_FAILED")
            );
        }
    }

    @Operation(summary = "Lister tous les rapports", description = "Récupère la liste de tous les rapports générés avec pagination")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<List<ReportResponse>>> getAllReports(
            @RequestParam(required = false) String reportType,
            @RequestParam(required = false) String generatedBy,
            HttpServletRequest request) {
        try {
            List<ReportResponse> reports = reportService.getAllReports(reportType, generatedBy);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "LIST_REPORTS",
                    "Report",
                    null,
                    null,
                    "Liste des rapports" +
                            (reportType != null ? " de type " + reportType : "") +
                            (generatedBy != null ? " générés par " + generatedBy : "") + " récupérée",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Liste des rapports récupérée avec succès", reports));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des rapports: " + e.getMessage(), "REPORT_LIST_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer un rapport par ID", description = "Récupère les détails d'un rapport spécifique")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> getReportById(@PathVariable Long id, HttpServletRequest request) {
        try {
            return reportService.getReportById(id)
                    .map(report -> {
                        auditLogService.logAction(
                                request.getUserPrincipal().getName(),
                                "VIEW_REPORT",
                                "Report",
                                report.getId(),
                                null,
                                "Rapport consulté: " + report.getReportName(),
                                request
                        );
                        return ResponseEntity.ok(ApiResponse.success("Rapport trouvé", report));
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération du rapport: " + e.getMessage(), "REPORT_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Télécharger un rapport", description = "Télécharge un rapport généré précédemment")
    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id, HttpServletRequest request) {
        try {
            ReportResponse report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Rapport non trouvé"));

            byte[] fileBytes = reportService.downloadReport(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(getMediaType(report.getFormat()));
            headers.setContentDispositionFormData(report.getReportName(), report.getFileName());
            headers.setContentLength(fileBytes.length);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DOWNLOAD_REPORT",
                    "Report",
                    report.getId(),
                    null,
                    "Rapport téléchargé: " + report.getReportName(),
                    request
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new byte[0]);
        }
    }

    @Operation(summary = "Supprimer un rapport", description = "Supprime un rapport généré")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable Long id, HttpServletRequest request) {
        try {
            ReportResponse report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Rapport non trouvé"));

            reportService.deleteReport(id);

            auditLogService.logAction(
                    request.getUserPrincipal().getName(),
                    "DELETE_REPORT",
                    "Report",
                    id,
                    null,
                    "Rapport supprimé: " + report.getReportName(),
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la suppression du rapport: " + e.getMessage(), "REPORT_DELETION_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un rapport d'employés", description = "Génère un rapport spécifique pour les employés")
    @PostMapping("/employees")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generateEmployeeReport(
            @RequestParam(required = false) List<Long> departmentIds,
            @RequestParam(required = false) List<String> statuses,
            @RequestParam(required = false) String format,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportRequest reportRequest = new ReportRequest();
            reportRequest.setReportType("EMPLOYEE_LIST");
            reportRequest.setFormat(format != null ? format : "PDF");
            reportRequest.setParameters(Map.of(
                    "departmentIds", departmentIds,
                    "statuses", statuses
            ));

            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_EMPLOYEE_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport d'employés généré (format: " + format + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport d'employés généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport d'employés: " + e.getMessage(), "EMPLOYEE_REPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un rapport de paie", description = "Génère un rapport spécifique pour la paie")
    @PostMapping("/payrolls")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generatePayrollReport(
            @RequestParam String month,
            @RequestParam(required = false) List<Long> departmentIds,
            @RequestParam(required = false) String format,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportRequest reportRequest = new ReportRequest();
            reportRequest.setReportType("PAYROLL_SUMMARY");
            reportRequest.setFormat(format != null ? format : "PDF");
            reportRequest.setParameters(Map.of(
                    "month", month,
                    "departmentIds", departmentIds
            ));

            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_PAYROLL_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport de paie généré pour le mois " + month + " (format: " + format + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport de paie généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport de paie: " + e.getMessage(), "PAYROLL_REPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un rapport de congés", description = "Génère un rapport spécifique pour les congés")
    @PostMapping("/leaves")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generateLeaveReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) List<String> types,
            @RequestParam(required = false) List<String> statuses,
            @RequestParam(required = false) List<Long> departmentIds,
            @RequestParam(required = false) String format,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportRequest reportRequest = new ReportRequest();
            reportRequest.setReportType("LEAVE_REPORT");
            reportRequest.setFormat(format != null ? format : "PDF");
            reportRequest.setParameters(Map.of(
                    "startDate", startDate,
                    "endDate", endDate,
                    "types", types,
                    "statuses", statuses,
                    "departmentIds", departmentIds
            ));

            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_LEAVE_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport de congés généré (période: " + startDate + " à " + endDate + ", format: " + format + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport de congés généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport de congés: " + e.getMessage(), "LEAVE_REPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un rapport de pointages", description = "Génère un rapport spécifique pour les pointages")
    @PostMapping("/time-entries")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generateTimeEntryReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) List<Long> departmentIds,
            @RequestParam(required = false) List<Long> employeeIds,
            @RequestParam(required = false) String format,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportRequest reportRequest = new ReportRequest();
            reportRequest.setReportType("TIME_TRACKING");
            reportRequest.setFormat(format != null ? format : "PDF");
            reportRequest.setParameters(Map.of(
                    "startDate", startDate,
                    "endDate", endDate,
                    "departmentIds", departmentIds,
                    "employeeIds", employeeIds
            ));

            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_TIME_ENTRY_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport de pointages généré (période: " + startDate + " à " + endDate + ", format: " + format + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport de pointages généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport de pointages: " + e.getMessage(), "TIME_ENTRY_REPORT_FAILED")
            );
        }
    }

    @Operation(summary = "Générer un rapport de contrats", description = "Génère un rapport spécifique pour les contrats")
    @PostMapping("/contracts")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ReportResponse>> generateContractReport(
            @RequestParam(required = false) String expiryDate,
            @RequestParam(required = false) List<String> types,
            @RequestParam(required = false) List<String> statuses,
            @RequestParam(required = false) List<Long> departmentIds,
            @RequestParam(required = false) String format,
            HttpServletRequest request) {
        try {
            String username = request.getUserPrincipal().getName();
            ReportRequest reportRequest = new ReportRequest();
            reportRequest.setReportType("CONTRACT_EXPIRY");
            reportRequest.setFormat(format != null ? format : "PDF");
            reportRequest.setParameters(Map.of(
                    "expiryDate", expiryDate,
                    "types", types,
                    "statuses", statuses,
                    "departmentIds", departmentIds
            ));

            ReportResponse response = reportService.generateReport(reportRequest, username);

            auditLogService.logAction(
                    username,
                    "GENERATE_CONTRACT_REPORT",
                    "Report",
                    response.getId(),
                    null,
                    "Rapport de contrats généré (date d'expiration: " + expiryDate + ", format: " + format + ")",
                    request
            );

            return ResponseEntity.ok(ApiResponse.success("Rapport de contrats généré avec succès", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.error("Erreur lors de la génération du rapport de contrats: " + e.getMessage(), "CONTRACT_REPORT_FAILED")
            );
        }
    }

    private MediaType getMediaType(String format) {
        switch (format.toUpperCase()) {
            case "PDF":
                return MediaType.APPLICATION_PDF;
            case "EXCEL":
            case "XLSX":
                return MediaType.APPLICATION_OCTET_STREAM;
            case "CSV":
                return MediaType.parseMediaType("text/csv");
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}