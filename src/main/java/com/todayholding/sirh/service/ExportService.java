package com.todayholding.sirh.service;

import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private TimeEntryRepository timeEntryRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    public ByteArrayInputStream exportEmployeesToExcel(List<Long> employeeIds) throws IOException {
        List<Employee> employees = employeeRepository.findAllById(employeeIds);
        return generateEmployeeExcel(employees);
    }

    public ByteArrayInputStream exportContractsToExcel(List<Long> contractIds) throws IOException {
        List<Contract> contracts = contractRepository.findAllById(contractIds);
        return generateContractExcel(contracts);
    }

    public ByteArrayInputStream exportLeavesToExcel(List<Long> leaveIds) throws IOException {
        List<Leave> leaves = leaveRepository.findAllById(leaveIds);
        return generateLeaveExcel(leaves);
    }

    public ByteArrayInputStream exportTimeEntriesToExcel(List<Long> timeEntryIds) throws IOException {
        List<TimeEntry> timeEntries = timeEntryRepository.findAllById(timeEntryIds);
        return generateTimeEntryExcel(timeEntries);
    }

    public ByteArrayInputStream exportPayrollsToExcel(List<Long> payrollIds) throws IOException {
        List<Payroll> payrolls = payrollRepository.findAllById(payrollIds);
        return generatePayrollExcel(payrolls);
    }

    private ByteArrayInputStream generateEmployeeExcel(List<Employee> employees) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Employés");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "Matricule", "Nom", "Prénom", "Email", "Téléphone",
                    "Date de Naissance", "Adresse", "Poste", "Service",
                    "Département", "Direction", "Date d'Embauche", "Statut"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (Employee employee : employees) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(employee.getId());
                row.createCell(1).setCellValue(employee.getMatricule());
                row.createCell(2).setCellValue(employee.getLastName());
                row.createCell(3).setCellValue(employee.getFirstName());
                row.createCell(4).setCellValue(employee.getUser() != null ? employee.getUser().getEmail() : "");
                row.createCell(5).setCellValue(employee.getContact());
                row.createCell(6).setCellValue(employee.getDob() != null ?
                        employee.getDob().format(String.valueOf(DateTimeFormatter.ofPattern("dd/MM/yyyy"))) : "");
                row.createCell(7).setCellValue(employee.getAddress());
                row.createCell(8).setCellValue(employee.getPosition());
                row.createCell(9).setCellValue(employee.getService());
                row.createCell(10).setCellValue(employee.getDepartment() != null ?
                        employee.getDepartment().getName() : "");
                row.createCell(11).setCellValue(employee.getDirection() != null ?
                        employee.getDirection() : "");
                row.createCell(12).setCellValue(employee.getHireDate() != null ?
                        employee.getHireDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(13).setCellValue(employee.getStatus());
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    private ByteArrayInputStream generateContractExcel(List<Contract> contracts) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Contrats");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "Numéro de Contrat", "Employé", "Matricule", "Type",
                    "Date de Début", "Date de Fin", "Salaire", "Statut", "Actif"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (Contract contract : contracts) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(contract.getId());
                row.createCell(1).setCellValue(contract.getContractNumber());
                row.createCell(2).setCellValue(contract.getEmployee() != null ?
                        contract.getEmployee().getFirstName() + " " + contract.getEmployee().getLastName() : "");
                row.createCell(3).setCellValue(contract.getEmployee() != null ?
                        contract.getEmployee().getMatricule() : "");
                row.createCell(4).setCellValue(contract.getType().name());
                row.createCell(5).setCellValue(contract.getStartDate() != null ?
                        contract.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(6).setCellValue(contract.getEndDate() != null ?
                        contract.getEndDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(7).setCellValue(contract.getSalary());
                row.createCell(8).setCellValue(contract.getStatus().name());
                row.createCell(9).setCellValue(contract.isActive());
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    private ByteArrayInputStream generateLeaveExcel(List<Leave> leaves) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Congés");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "Employé", "Matricule", "Type", "Date de Début",
                    "Date de Fin", "Jours", "Raison", "Statut", "Approuvé par", "Date d'Approbation"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (Leave leave : leaves) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(leave.getId());
                row.createCell(1).setCellValue(leave.getEmployee() != null ?
                        leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName() : "");
                row.createCell(2).setCellValue(leave.getEmployee() != null ?
                        leave.getEmployee().getMatricule() : "");
                row.createCell(3).setCellValue(leave.getType().name());
                row.createCell(4).setCellValue(leave.getStartDate() != null ?
                        leave.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(5).setCellValue(leave.getEndDate() != null ?
                        leave.getEndDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(6).setCellValue(leave.getDays());
                row.createCell(7).setCellValue(leave.getReason() != null ? leave.getReason() : "");
                row.createCell(8).setCellValue(leave.getStatus().name());
                row.createCell(9).setCellValue(leave.getApprover() != null ?
                        leave.getApprover().getUsername() : "");
                row.createCell(10).setCellValue(leave.getApprovalDate() != null ?
                        leave.getApprovalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    private ByteArrayInputStream generateTimeEntryExcel(List<TimeEntry> timeEntries) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Pointages");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "Employé", "Matricule", "Date", "Heure de Début",
                    "Heure de Fin", "Durée (heures)", "Site", "Activité", "Statut"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (TimeEntry timeEntry : timeEntries) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(timeEntry.getId());
                row.createCell(1).setCellValue(timeEntry.getEmployee() != null ?
                        timeEntry.getEmployee().getFirstName() + " " + timeEntry.getEmployee().getLastName() : "");
                row.createCell(2).setCellValue(timeEntry.getEmployee() != null ?
                        timeEntry.getEmployee().getMatricule() : "");
                row.createCell(3).setCellValue(timeEntry.getStartTime() != null ?
                        timeEntry.getStartTime().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                row.createCell(4).setCellValue(timeEntry.getStartTime() != null ?
                        timeEntry.getStartTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "");
                row.createCell(5).setCellValue(timeEntry.getEndTime() != null ?
                        timeEntry.getEndTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "");
                row.createCell(6).setCellValue(timeEntry.getDurationSeconds() / 3600.0);
                row.createCell(7).setCellValue(timeEntry.getSite() != null ? timeEntry.getSite() : "");
                row.createCell(8).setCellValue(timeEntry.getActivity() != null ? timeEntry.getActivity() : "");
                row.createCell(9).setCellValue(timeEntry.getStatus().name());
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

    private ByteArrayInputStream generatePayrollExcel(List<Payroll> payrolls) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Paie");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "Employé", "Matricule", "Mois", "Salaire Brut",
                    "Retenues", "Impôts", "Salaire Net", "Date de Génération"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (Payroll payroll : payrolls) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(payroll.getId());
                row.createCell(1).setCellValue(payroll.getEmployee() != null ?
                        payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName() : "");
                row.createCell(2).setCellValue(payroll.getEmployee() != null ?
                        payroll.getEmployee().getMatricule() : "");
                row.createCell(3).setCellValue(payroll.getMonth() != null ?
                        payroll.getMonth().toString() : "");
                row.createCell(4).setCellValue(payroll.getGrossSalary());
                row.createCell(5).setCellValue(payroll.getDeductions());
                row.createCell(6).setCellValue(payroll.getTaxes());
                row.createCell(7).setCellValue(payroll.getNetSalary());
                row.createCell(8).setCellValue(payroll.getGeneratedAt() != null ?
                        payroll.getGeneratedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }
}