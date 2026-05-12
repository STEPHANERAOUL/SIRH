package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.ReportRequest;
import com.todayholding.sirh.dto.response.ReportResponse;
import com.todayholding.sirh.model.Report;
import com.todayholding.sirh.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private DocumentService documentService;

    /**
     * Génère un rapport personnalisé.
     */
    @Transactional
    public ReportResponse generateReport(ReportRequest reportRequest, String createdBy) {
        Report report = Report.builder()
                .reportName(reportRequest.getReportName())
                .reportType(reportRequest.getReportType())
                .format(reportRequest.getFormat())
                .parameters(reportRequest.getParameters())
                .status("GENERATING")
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        Report savedReport = reportRepository.save(report);

        try {
            byte[] reportData;
            String fileName;

            switch (reportRequest.getReportType()) {
                case "EMPLOYEE_LIST":
                    reportData = generateEmployeeReport(reportRequest.getParameters());
                    fileName = "employee_list." + reportRequest.getFormat().toLowerCase();
                    break;
                case "LEAVE_REPORT":
                    reportData = generateLeaveReport(reportRequest.getParameters());
                    fileName = "leave_report." + reportRequest.getFormat().toLowerCase();
                    break;
                case "PAYROLL_SUMMARY":
                    reportData = generatePayrollReport(reportRequest.getParameters());
                    fileName = "payroll_summary." + reportRequest.getFormat().toLowerCase();
                    break;
                case "TIME_TRACKING":
                    reportData = generateTimeTrackingReport(reportRequest.getParameters());
                    fileName = "time_tracking." + reportRequest.getFormat().toLowerCase();
                    break;
                case "CONTRACT_EXPIRY":
                    reportData = generateContractExpiryReport(reportRequest.getParameters());
                    fileName = "contract_expiry." + reportRequest.getFormat().toLowerCase();
                    break;
                default:
                    throw new RuntimeException("Type de rapport non supporté: " + reportRequest.getReportType());
            }

            // Sauvegarder le rapport dans le système de fichiers
            String filePath = documentService.saveReportFile(savedReport.getId(), fileName, reportData);

            // Mettre à jour le rapport
            savedReport.setFilePath(filePath);
            savedReport.setFileName(fileName);
            savedReport.setFileSize((long) reportData.length);
            savedReport.setStatus("COMPLETED");
            savedReport.setCompletedAt(LocalDateTime.now());
            reportRepository.save(savedReport);

            auditLogService.logAction(
                    createdBy,
                    "GENERATE_REPORT",
                    "Report",
                    savedReport.getId(),
                    null,
                    "Rapport généré: " + savedReport.getReportName() + " (type: " + savedReport.getReportType() + ")",
                    null
            );

            return mapToReportResponse(savedReport);

        } catch (Exception e) {
            savedReport.setStatus("FAILED");
            savedReport.setFailureReason(e.getMessage());
            savedReport.setCompletedAt(LocalDateTime.now());
            reportRepository.save(savedReport);

            auditLogService.logAction(
                    createdBy,
                    "GENERATE_REPORT_FAILED",
                    "Report",
                    savedReport.getId(),
                    null,
                    "Échec de la génération du rapport: " + e.getMessage(),
                    null
            );

            throw new RuntimeException("Échec de la génération du rapport: " + e.getMessage(), e);
        }
    }

    /**
     * Génère un rapport de liste d'employés.
     */
    private byte[] generateEmployeeReport(Map<String, Object> parameters) throws IOException {
        List<Long> departmentIds = (List<Long>) parameters.get("departmentIds");
        List<String> statuses = (List<String>) parameters.get("statuses");

        List<com.todayholding.sirh.model.Employee> employees;
        if (departmentIds != null && !departmentIds.isEmpty()) {
            employees = employeeRepository.findByDepartmentIdIn(departmentIds);
        } else {
            employees = employeeRepository.findAll();
        }

        if (statuses != null && !statuses.isEmpty()) {
            employees = employees.stream()
                    .filter(employee -> statuses.contains(employee.getStatus()))
                    .collect(Collectors.toList());
        }

        // Créer un classeur Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Liste des Employés");

        // Créer l'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Matricule", "Nom", "Prénom", "Poste", "Département", "Service", "Direction", "Statut", "Date d'Embauche", "Email", "Téléphone"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Ajouter les données
        int rowNum = 1;
        for (com.todayholding.sirh.model.Employee employee : employees) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(employee.getMatricule());
            row.createCell(1).setCellValue(employee.getLastName());
            row.createCell(2).setCellValue(employee.getFirstName());
            row.createCell(3).setCellValue(employee.getPosition());
            row.createCell(4).setCellValue(employee.getDepartment() != null ? employee.getDepartment().getName() : "");
            row.createCell(5).setCellValue(employee.getService());
            row.createCell(6).setCellValue(employee.getDirection());
            row.createCell(7).setCellValue(employee.getStatus());
            row.createCell(8).setCellValue(employee.getHireDate() != null ? employee.getHireDate().toString() : "");
            row.createCell(9).setCellValue(employee.getUser() != null ? employee.getUser().getEmail() : "");
            row.createCell(10).setCellValue(employee.getContact() != null ? employee.getContact() : "");
        }

        // Ajuster la taille des colonnes
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Convertir en byte[]
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    /**
     * Génère un rapport de congés.
     */
    private byte[] generateLeaveReport(Map<String, Object> parameters) throws IOException {
        String startDate = (String) parameters.get("startDate");
        String endDate = (String) parameters.get("endDate");
        List<String> types = (List<String>) parameters.get("types");
        List<String> statuses = (List<String>) parameters.get("statuses");
        List<Long> departmentIds = (List<Long>) parameters.get("departmentIds");

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        List<com.todayholding.sirh.model.Leave> leaves;
        if (start != null && end != null && types != null && statuses != null && departmentIds != null) {
            leaves = leaveRepository.findByStartDateBetweenAndTypeInAndStatusInAndEmployeeDepartmentIdIn(
                    start, end, types, statuses, departmentIds);
        } else if (start != null && end != null) {
            leaves = leaveRepository.findByStartDateBetween(start, end);
        } else {
            leaves = leaveRepository.findAll();
        }

        // Créer un classeur Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Rapport des Congés");

        // Créer l'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Matricule", "Nom", "Type", "Statut", "Date de Début", "Date de Fin", "Durée (jours)", "Raison", "Approuvé par", "Date d'Approbation"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Ajouter les données
        int rowNum = 1;
        for (com.todayholding.sirh.model.Leave leave : leaves) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(leave.getId());
            row.createCell(1).setCellValue(leave.getEmployee().getMatricule());
            row.createCell(2).setCellValue(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName());
            row.createCell(3).setCellValue(leave.getType());
            row.createCell(4).setCellValue(leave.getStatus());
            row.createCell(5).setCellValue(leave.getStartDate().toString());
            row.createCell(6).setCellValue(leave.getEndDate().toString());
            row.createCell(7).setCellValue(leave.getDuration());
            row.createCell(8).setCellValue(leave.getReason() != null ? leave.getReason() : "");
            row.createCell(9).setCellValue(leave.getApprovedBy() != null ? leave.getApprovedBy().getUsername() : "");
            row.createCell(10).setCellValue(leave.getApprovedAt() != null ? leave.getApprovedAt().toString() : "");
        }

        // Ajuster la taille des colonnes
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Convertir en byte[]
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    /**
     * Génère un rapport de paie.
     */
    private byte[] generatePayrollReport(Map<String, Object> parameters) throws IOException {
        String month = (String) parameters.get("month");
        List<Long> departmentIds = (List<Long>) parameters.get("departmentIds");

        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<com.todayholding.sirh.model.Payroll> payrolls;
        if (departmentIds != null && !departmentIds.isEmpty()) {
            payrolls = payrollRepository.findByMonthAndEmployeeDepartmentIdIn(month, departmentIds);
        } else {
            payrolls = payrollRepository.findByMonth(month);
        }

        // Créer un classeur Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Rapport de Paie");

        // Créer l'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Matricule", "Nom", "Mois", "Salaire Brut", "Taxes", "Cotisations Sociales", "Salaire Net", "Statut", "Date de Paie"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Ajouter les données
        int rowNum = 1;
        for (com.todayholding.sirh.model.Payroll payroll : payrolls) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(payroll.getId());
            row.createCell(1).setCellValue(payroll.getEmployee().getMatricule());
            row.createCell(2).setCellValue(payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
            row.createCell(3).setCellValue(payroll.getMonth().toString());
            row.createCell(4).setCellValue(payroll.getGrossSalary());
            row.createCell(5).setCellValue(payroll.getTotalTaxes());
            row.createCell(6).setCellValue(payroll.getTotalSocialContributions());
            row.createCell(7).setCellValue(payroll.getNetSalary());
            row.createCell(8).setCellValue(payroll.getStatus());
            row.createCell(9).setCellValue(payroll.getPaymentDate() != null ? payroll.getPaymentDate().toString() : "");
        }

        // Ajuster la taille des colonnes
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Convertir en byte[]
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    /**
     * Génère un rapport de pointages.
     */
    private byte[] generateTimeTrackingReport(Map<String, Object> parameters) throws IOException {
        String startDate = (String) parameters.get("startDate");
        String endDate = (String) parameters.get("endDate");
        List<Long> departmentIds = (List<Long>) parameters.get("departmentIds");
        List<Long> employeeIds = (List<Long>) parameters.get("employeeIds");

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        List<com.todayholding.sirh.model.TimeEntry> timeEntries;
        if (employeeIds != null && !employeeIds.isEmpty() && start != null && end != null) {
            timeEntries = timeEntryRepository.findByEmployeeIdInAndStartTimeBetween(
                    employeeIds, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        } else if (departmentIds != null && !departmentIds.isEmpty() && start != null && end != null) {
            timeEntries = timeEntryRepository.findByDepartmentIdInAndStartTimeBetween(
                    departmentIds, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        } else if (start != null && end != null) {
            timeEntries = timeEntryRepository.findByStartTimeBetween(
                    start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        } else {
            timeEntries = timeEntryRepository.findAll();
        }

        // Créer un classeur Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Rapport de Pointages");

        // Créer l'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Matricule", "Nom", "Date", "Heure de Début", "Heure de Fin", "Durée", "Type", "Statut", "Description"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Ajouter les données
        int rowNum = 1;
        for (com.todayholding.sirh.model.TimeEntry timeEntry : timeEntries) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(timeEntry.getId());
            row.createCell(1).setCellValue(timeEntry.getEmployee().getMatricule());
            row.createCell(2).setCellValue(timeEntry.getEmployee().getFirstName() + " " + timeEntry.getEmployee().getLastName());
            row.createCell(3).setCellValue(timeEntry.getStartTime().toLocalDate().toString());
            row.createCell(4).setCellValue(timeEntry.getStartTime().toLocalTime().toString());
            row.createCell(5).setCellValue(timeEntry.getEndTime() != null ? timeEntry.getEndTime().toLocalTime().toString() : "");
            row.createCell(6).setCellValue(timeEntry.getDurationFormatted());
            row.createCell(7).setCellValue(timeEntry.getType());
            row.createCell(8).setCellValue(timeEntry.getStatus());
            row.createCell(9).setCellValue(timeEntry.getDescription() != null ? timeEntry.getDescription() : "");
        }

        // Ajuster la taille des colonnes
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Convertir en byte[]
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    /**
     * Génère un rapport d'expiration des contrats.
     */
    private byte[] generateContractExpiryReport(Map<String, Object> parameters) throws IOException {
        String expiryDate = (String) parameters.get("expiryDate");
        List<String> types = (List<String>) parameters.get("types");
        List<String> statuses = (List<String>) parameters.get("statuses");
        List<Long> departmentIds = (List<Long>) parameters.get("departmentIds");

        LocalDate expiry = expiryDate != null ? LocalDate.parse(expiryDate) : null;

        List<com.todayholding.sirh.model.Contract> contracts;
        if (expiry != null && types != null && statuses != null && departmentIds != null) {
            contracts = contractRepository.findByEndDateAndTypeInAndStatusInAndDepartmentIdIn(
                    expiry, types, statuses, departmentIds);
        } else if (expiry != null) {
            contracts = contractRepository.findByEndDate(expiry);
        } else {
            contracts = contractRepository.findAll();
        }

        // Créer un classeur Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Expiration des Contrats");

        // Créer l'en-tête
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Matricule", "Nom", "Type", "Statut", "Date de Début", "Date de Fin", "Salaire", "Poste", "Département", "Jours Restants"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Ajouter les données
        int rowNum = 1;
        LocalDate today = LocalDate.now();
        for (com.todayholding.sirh.model.Contract contract : contracts) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(contract.getId());
            row.createCell(1).setCellValue(contract.getEmployee().getMatricule());
            row.createCell(2).setCellValue(contract.getEmployee().getFirstName() + " " + contract.getEmployee().getLastName());
            row.createCell(3).setCellValue(contract.getType());
            row.createCell(4).setCellValue(contract.getStatus());
            row.createCell(5).setCellValue(contract.getStartDate().toString());
            row.createCell(6).setCellValue(contract.getEndDate().toString());
            row.createCell(7).setCellValue(contract.getSalary());
            row.createCell(8).setCellValue(contract.getPosition());
            row.createCell(9).setCellValue(contract.getDepartment() != null ? contract.getDepartment().getName() : "");

            // Calculer les jours restants
            long daysRemaining = contract.getEndDate() != null ?
                    java.time.temporal.ChronoUnit.DAYS.between(today, contract.getEndDate()) : 0;
            row.createCell(10).setCellValue(daysRemaining);
        }

        // Ajuster la taille des colonnes
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Convertir en byte[]
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream.toByteArray();
    }

    /**
     * Récupère tous les rapports avec pagination.
     */
    public Page<ReportResponse> getAllReports(String reportType, String generatedBy, Pageable pageable) {
        Page<Report> reports;
        if (reportType != null && generatedBy != null) {
            reports = reportRepository.findByReportTypeAndCreatedBy(reportType, generatedBy, pageable);
        } else if (reportType != null) {
            reports = reportRepository.findByReportType(reportType, pageable);
        } else if (generatedBy != null) {
            reports = reportRepository.findByCreatedBy(generatedBy, pageable);
        } else {
            reports = reportRepository.findAll(pageable);
        }
        return reports.map(this::mapToReportResponse);
    }

    /**
     * Récupère un rapport par son ID.
     */
    public Optional<ReportResponse> getReportById(Long id) {
        return reportRepository.findById(id)
                .map(this::mapToReportResponse);
    }

    /**
     * Télécharge un rapport.
     */
    public byte[] downloadReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rapport non trouvé"));
        return documentService.downloadReportFile(report.getFilePath());
    }

    /**
     * Supprime un rapport.
     */
    @Transactional
    public void deleteReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rapport non trouvé"));

        // Supprimer le fichier du rapport
        documentService.deleteReportFile(report.getFilePath());

        reportRepository.delete(report);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_REPORT",
                "Report",
                id,
                null,
                "Rapport supprimé: " + report.getReportName(),
                null
        );
    }

    /**
     * Convertit une entité Report en ReportResponse.
     */
    private ReportResponse mapToReportResponse(Report report) {
        return ReportResponse.builder()
                .id(report.getId())
                .reportName(report.getReportName())
                .reportType(report.getReportType())
                .format(report.getFormat())
                .parameters(report.getParameters())
                .fileName(report.getFileName())
                .fileSize(report.getFileSize())
                .fileUrl(documentService.getFileUrl(report.getFilePath()))
                .status(report.getStatus())
                .createdAt(report.getCreatedAt())
                .createdBy(report.getCreatedBy())
                .completedAt(report.getCompletedAt())
                .failureReason(report.getFailureReason())
                .build();
    }
}
