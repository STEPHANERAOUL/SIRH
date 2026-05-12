package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.PayrollAdjustmentRequest;
import com.todayholding.sirh.dto.response.PayrollResponse;
import com.todayholding.sirh.dto.response.PayrollSummaryResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PayrollService {
    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private BankDetailsRepository bankDetailsRepository;

    @Autowired
    private PayrollTaxRepository payrollTaxRepository;

    @Autowired
    private PayrollTaxDetailRepository payrollTaxDetailRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public PayrollResponse generatePayroll(Long employeeId, YearMonth month) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Vérifier si une paie existe déjà pour ce mois
        Optional<Payroll> existingPayroll = payrollRepository.findByEmployeeIdAndMonth(employeeId, month);
        if (existingPayroll.isPresent()) {
            throw new RuntimeException("Une paie existe déjà pour cet employé et ce mois: " + month);
        }

        // Récupérer le contrat actif
        Contract activeContract = contractRepository.findByEmployeeIdAndIsActiveTrue(employeeId)
                .orElseThrow(() -> new RuntimeException("Aucun contrat actif trouvé pour cet employé"));

        // Récupérer les détails bancaires
        BankDetails bankDetails = bankDetailsRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId)
                .orElse(null);

        // Calculer le salaire brut
        double grossSalary = activeContract.getSalary();

        // Récupérer les taxes applicables (Cameroun par défaut)
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue("CM");

        // Calculer les retenues et impôts
        double totalDeductions = 0;
        double totalTaxes = 0;
        List<PayrollTaxDetail> taxDetails = new ArrayList<>();

        for (PayrollTax tax : taxes) {
            double taxAmount = calculateTaxAmount(grossSalary, tax);

            PayrollTaxDetail taxDetail = new PayrollTaxDetail();
            taxDetail.setTax(tax);
            taxDetail.setBaseAmount(grossSalary);
            taxDetail.setAmount(taxAmount);
            taxDetail.setRate(tax.getRate());
            taxDetail.setIsPercentage(tax.isPercentage());

            taxDetails.add(taxDetail);

            if (tax.isEmployerContribution()) {
                totalTaxes += taxAmount;
            } else {
                totalDeductions += taxAmount;
            }
        }

        double netSalary = grossSalary - totalDeductions - totalTaxes;

        // Créer la paie
        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setMonth(month);
        payroll.setGrossSalary(grossSalary);
        payroll.setNetSalary(netSalary);
        payroll.setDeductions(totalDeductions);
        payroll.setTaxes(totalTaxes);
        payroll.setGeneratedAt(LocalDate.now());
        payroll.setPaymentMethod(bankDetails != null ? "BANK_TRANSFER" : "CASH");
        payroll.setBankTransferStatus(bankDetails != null ? "PENDING" : "N/A");

        // Sauvegarder la paie
        Payroll savedPayroll = payrollRepository.save(payroll);

        // Sauvegarder les détails des taxes
        for (PayrollTaxDetail taxDetail : taxDetails) {
            taxDetail.setPayroll(savedPayroll);
        }
        payrollTaxDetailRepository.saveAll(taxDetails);

        // Générer le PDF
        try {
            byte[] pdfBytes = pdfGeneratorService.generatePayrollPdf(savedPayroll);
            savedPayroll.setPdfBulletin(pdfBytes);
            payrollRepository.save(savedPayroll);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF de paie: " + e.getMessage());
        }

        // Envoyer une notification à l'employé
        notificationService.sendPayrollNotification(savedPayroll);

        return mapToPayrollResponse(savedPayroll);
    }

    @Transactional
    public PayrollResponse generatePayrollForAllEmployees(YearMonth month) {
        List<Employee> activeEmployees = employeeRepository.findByStatus("ACTIF");
        List<PayrollResponse> generatedPayrolls = new ArrayList<>();

        for (Employee employee : activeEmployees) {
            try {
                PayrollResponse payrollResponse = generatePayroll(employee.getId(), month);
                generatedPayrolls.add(payrollResponse);
            } catch (Exception e) {
                System.err.println("Erreur lors de la génération de la paie pour l'employé " +
                        employee.getMatricule() + ": " + e.getMessage());
            }
        }

        if (generatedPayrolls.isEmpty()) {
            throw new RuntimeException("Aucune paie générée");
        }

        // Retourner la première paie générée (ou créer une réponse synthétique)
        return generatedPayrolls.get(0);
    }

    @Transactional
    public PayrollResponse adjustPayroll(PayrollAdjustmentRequest adjustmentRequest) {
        Payroll payroll = payrollRepository.findById(adjustmentRequest.getPayrollId())
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        double adjustmentAmount = adjustmentRequest.getAmount();
        String adjustmentType = adjustmentRequest.getAdjustmentType();

        switch (adjustmentType.toUpperCase()) {
            case "BONUS":
                payroll.setGrossSalary(payroll.getGrossSalary() + adjustmentAmount);
                payroll.setNetSalary(payroll.getNetSalary() + adjustmentAmount);
                break;
            case "PENALTY":
                payroll.setGrossSalary(payroll.getGrossSalary() - adjustmentAmount);
                payroll.setNetSalary(payroll.getNetSalary() - adjustmentAmount);
                break;
            case "CORRECTION":
                // Pour une correction, on ajuste directement le net
                payroll.setNetSalary(payroll.getNetSalary() + adjustmentAmount);
                break;
            default:
                throw new RuntimeException("Type d'ajustement non supporté: " + adjustmentType);
        }

        // Recalculer les détails fiscaux si nécessaire
        recalculatePayrollTaxes(payroll);

        payroll.setUpdatedAt(LocalDateTime.now());
        Payroll updatedPayroll = payrollRepository.save(payroll);

        // Régénérer le PDF
        try {
            byte[] pdfBytes = pdfGeneratorService.generatePayrollPdf(updatedPayroll);
            updatedPayroll.setPdfBulletin(pdfBytes);
            payrollRepository.save(updatedPayroll);
        } catch (Exception e) {
            System.err.println("Erreur lors de la régénération du PDF après ajustement: " + e.getMessage());
        }

        return mapToPayrollResponse(updatedPayroll);
    }

    @Transactional
    public void processBankTransfers() {
        List<Payroll> pendingTransfers = payrollRepository.findByBankTransferStatusAndPaymentMethod("PENDING", "BANK_TRANSFER");

        for (Payroll payroll : pendingTransfers) {
            BankDetails bankDetails = bankDetailsRepository.findByEmployeeIdAndIsPrimaryTrue(payroll.getEmployee().getId())
                    .orElse(null);

            if (bankDetails != null) {
                // Simuler le virement bancaire (en production, appeler une API bancaire)
                boolean transferSuccess = simulateBankTransfer(
                        bankDetails.getAccountNumber(),
                        bankDetails.getBankName(),
                        payroll.getNetSalary(),
                        bankDetails.getCurrency()
                );

                if (transferSuccess) {
                    payroll.setBankTransferStatus("COMPLETED");
                    payroll.setBankTransferDate(LocalDateTime.now());
                    payroll.setBankTransferReference(generateTransferReference());
                } else {
                    payroll.setBankTransferStatus("FAILED");
                    payroll.setBankTransferDate(LocalDateTime.now());
                }

                payrollRepository.save(payroll);
            } else {
                payroll.setBankTransferStatus("FAILED");
                payroll.setBankTransferDate(LocalDateTime.now());
                payroll.setBankTransferReference("No bank details found");
                payrollRepository.save(payroll);
            }
        }
    }

    public List<PayrollResponse> getPayrollsByEmployeeId(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToPayrollResponse)
                .collect(Collectors.toList());
    }

    public Optional<PayrollResponse> getPayrollById(Long id) {
        return payrollRepository.findById(id)
                .map(this::mapToPayrollResponse);
    }

    public Optional<PayrollResponse> getPayrollByEmployeeIdAndMonth(Long employeeId, YearMonth month) {
        return payrollRepository.findByEmployeeIdAndMonth(employeeId, month)
                .map(this::mapToPayrollResponse);
    }

    public List<PayrollSummaryResponse> getPayrollSummaryByMonth(YearMonth month) {
        List<Payroll> payrolls = payrollRepository.findByMonth(month);

        return payrolls.stream()
                .map(payroll -> {
                    PayrollSummaryResponse summary = new PayrollSummaryResponse();
                    summary.setId(payroll.getId());
                    summary.setMonth(payroll.getMonth());
                    summary.setGrossSalary(payroll.getGrossSalary());
                    summary.setNetSalary(payroll.getNetSalary());
                    summary.setDeductions(payroll.getDeductions());
                    summary.setTaxes(payroll.getTaxes());
                    summary.setGeneratedAt(payroll.getGeneratedAt());
                    summary.setPaymentMethod(payroll.getPaymentMethod());
                    summary.setBankTransferStatus(payroll.getBankTransferStatus());
                    if (payroll.getEmployee() != null) {
                        summary.setEmployeeId(payroll.getEmployee().getId());
                        summary.setEmployeeMatricule(payroll.getEmployee().getMatricule());
                        summary.setEmployeeName(payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
                    }
                    return summary;
                })
                .collect(Collectors.toList());
    }

    public double getTotalPayrollAmountForMonth(YearMonth month) {
        return payrollRepository.findByMonth(month).stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum();
    }

    @Transactional
    public void deletePayroll(Long id) {
        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));
        payrollRepository.delete(payroll);
    }

    private double calculateTaxAmount(double baseAmount, PayrollTax tax) {
        if (tax.isPercentage()) {
            return baseAmount * tax.getRate();
        } else {
            return tax.getFixedAmount();
        }
    }

    private void recalculatePayrollTaxes(Payroll payroll) {
        // Supprimer les anciens détails de taxes
        payrollTaxDetailRepository.deleteByPayrollId(payroll.getId());

        // Récupérer les taxes applicables
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue("CM");

        // Recalculer les détails des taxes
        List<PayrollTaxDetail> taxDetails = new ArrayList<>();
        double totalDeductions = 0;
        double totalTaxes = 0;

        for (PayrollTax tax : taxes) {
            double taxAmount = calculateTaxAmount(payroll.getGrossSalary(), tax);

            PayrollTaxDetail taxDetail = new PayrollTaxDetail();
            taxDetail.setPayroll(payroll);
            taxDetail.setTax(tax);
            taxDetail.setBaseAmount(payroll.getGrossSalary());
            taxDetail.setAmount(taxAmount);
            taxDetail.setRate(tax.getRate());
            taxDetail.setIsPercentage(tax.isPercentage());

            taxDetails.add(taxDetail);

            if (tax.isEmployerContribution()) {
                totalTaxes += taxAmount;
            } else {
                totalDeductions += taxAmount;
            }
        }

        // Mettre à jour les montants de la paie
        payroll.setDeductions(totalDeductions);
        payroll.setTaxes(totalTaxes);
        payroll.setNetSalary(payroll.getGrossSalary() - totalDeductions - totalTaxes);

        // Sauvegarder les nouveaux détails de taxes
        payrollTaxDetailRepository.saveAll(taxDetails);
    }

    private boolean simulateBankTransfer(String accountNumber, String bankName, double amount, String currency) {
        // En production, appeler une API bancaire réelle
        // Pour cet exemple, nous simulons un succès aléatoire
        Random random = new Random();
        return random.nextBoolean(); // 50% de chance de succès
    }

    private String generateTransferReference() {
        return "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private PayrollResponse mapToPayrollResponse(Payroll payroll) {
        PayrollResponse response = modelMapper.map(payroll, PayrollResponse.class);
        if (payroll.getEmployee() != null) {
            response.setEmployeeId(payroll.getEmployee().getId());
            response.setEmployeeMatricule(payroll.getEmployee().getMatricule());
            response.setEmployeeName(payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
        }
        return response;
    }
}