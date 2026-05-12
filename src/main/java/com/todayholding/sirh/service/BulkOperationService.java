package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.BulkEmployeeRequest;
import com.todayholding.sirh.dto.response.EmployeeResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import com.todayholding.sirh.util.MatriculeGenerator;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BulkOperationService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public List<EmployeeResponse> importEmployeesFromExcel(BulkEmployeeRequest bulkRequest) throws IOException {
        List<Employee> employees = new ArrayList<>();
        List<EmployeeResponse> responses = new ArrayList<>();

        try (InputStream is = bulkRequest.getFile().getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Ignorer l'en-tête

                try {
                    Employee employee = new Employee();
                    employee.setFirstName(getCellValueAsString(row.getCell(0)));
                    employee.setLastName(getCellValueAsString(row.getCell(1)));
                    employee.setDob(parseDate(getCellValueAsString(row.getCell(2))));
                    employee.setContact(getCellValueAsString(row.getCell(3)));
                    employee.setAddress(getCellValueAsString(row.getCell(4)));
                    employee.setEmail(getCellValueAsString(row.getCell(5)));
                    employee.setPosition(getCellValueAsString(row.getCell(6)));
                    employee.setService(getCellValueAsString(row.getCell(7)));
                    employee.setHireDate(LocalDate.now());
                    employee.setStatus("ACTIF");

                    // Déterminer le département
                    String departmentName = getCellValueAsString(row.getCell(8));
                    if (departmentName != null && !departmentName.isEmpty()) {
                        Department department = departmentRepository.findByName(departmentName)
                                .orElseThrow(() -> new RuntimeException("Department not found: " + departmentName));
                        employee.setDepartment(department);
                        employee.setDirection(department.getName());
                    } else if (bulkRequest.getDefaultDepartmentId() != null) {
                        Department department = departmentRepository.findById(bulkRequest.getDefaultDepartmentId())
                                .orElseThrow(() -> new RuntimeException("Default department not found"));
                        employee.setDepartment(department);
                        employee.setDirection(department.getName());
                    } else {
                        employee.setDirection(bulkRequest.getDefaultDirection() != null ?
                                bulkRequest.getDefaultDirection() : "INCONNU");
                    }

                    // Créer un utilisateur associé
                    User user = new User();
                    user.setUsername(generateUsername(employee.getFirstName(), employee.getLastName()));
                    user.setEmail(employee.getEmail());
                    user.setPassword(UUID.randomUUID().toString().substring(0, 8) + "123!@#");
                    user.setIsActive(true);

                    // Assigner les rôles par défaut
                    Set<Role> roles = bulkRequest.getDefaultRoles().stream()
                            .map(roleName -> roleRepository.findByName(roleName)
                                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                            .collect(Collectors.toSet());
                    user.setRoles(roles);

                    userRepository.save(user);
                    employee.setUser(user);

                    // Générer le matricule
                    String matricule = MatriculeGenerator.generateMatricule(employee);
                    employee.setMatricule(matricule);

                    Employee savedEmployee = employeeRepository.save(employee);
                    responses.add(mapToEmployeeResponse(savedEmployee));
                } catch (Exception e) {
                    // Ignorer les lignes invalides et continuer
                    System.err.println("Erreur à la ligne " + (row.getRowNum() + 1) + ": " + e.getMessage());
                }
            }
        }

        return responses;
    }

    @Transactional
    public byte[] exportEmployeesToExcel(List<Long> employeeIds) throws IOException {
        List<Employee> employees = employeeRepository.findAllById(employeeIds);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Employés");

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "Matricule", "Nom", "Prénom", "Email", "Téléphone", "Date de Naissance",
                    "Adresse", "Poste", "Service", "Département", "Date d'Embauche", "Statut"
            };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Données
            int rowNum = 1;
            for (Employee employee : employees) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(employee.getMatricule());
                row.createCell(1).setCellValue(employee.getLastName());
                row.createCell(2).setCellValue(employee.getFirstName());
                row.createCell(3).setCellValue(employee.getUser() != null ? employee.getUser().getEmail() : "");
                row.createCell(4).setCellValue(employee.getContact());
                row.createCell(5).setCellValue(employee.getDob() != null ? employee.getDob().toString() : "");
                row.createCell(6).setCellValue(employee.getAddress());
                row.createCell(7).setCellValue(employee.getPosition());
                row.createCell(8).setCellValue(employee.getService());
                row.createCell(9).setCellValue(employee.getDepartment() != null ? employee.getDepartment().getName() : "");
                row.createCell(10).setCellValue(employee.getHireDate() != null ? employee.getHireDate().toString() : "");
                row.createCell(11).setCellValue(employee.getStatus());
            }

            // Auto-size des colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            case BLANK: return "";
            default: return "";
        }
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    private String generateUsername(String firstName, String lastName) {
        String first = firstName.substring(0, Math.min(3, firstName.length())).toLowerCase();
        String last = lastName.substring(0, Math.min(5, lastName.length())).toLowerCase();
        return first + last + new Random().nextInt(1000);
    }

    private EmployeeResponse mapToEmployeeResponse(Employee employee) {
        EmployeeResponse response = modelMapper.map(employee, EmployeeResponse.class);
        if (employee.getUser() != null) {
            response.setUserId(employee.getUser().getId());
            response.setUsername(employee.getUser().getUsername());
            response.setEmail(employee.getUser().getEmail());
        }
        if (employee.getDepartment() != null) {
            response.setDepartmentId(employee.getDepartment().getId());
            response.setDepartment(employee.getDepartment().getName());
        }
        return response;
    }
}