package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.PayrollTaxRequest;
import com.todayholding.sirh.dto.response.PayrollTaxDetailResponse;
import com.todayholding.sirh.dto.response.PayrollTaxResponse;
import com.todayholding.sirh.model.Payroll;
import com.todayholding.sirh.model.PayrollTax;
import com.todayholding.sirh.model.PayrollTaxDetail;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.PayrollRepository;
import com.todayholding.sirh.repository.PayrollTaxDetailRepository;
import com.todayholding.sirh.repository.PayrollTaxRepository;
import com.todayholding.sirh.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PayrollTaxService {

    @Autowired
    private PayrollTaxRepository payrollTaxRepository;

    @Autowired
    private PayrollTaxDetailRepository payrollTaxDetailRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Créer une taxe de paie.
     */
    @Transactional
    public PayrollTaxResponse createPayrollTax(PayrollTaxRequest payrollTaxRequest) {
        PayrollTax payrollTax = PayrollTax.builder()
                .name(payrollTaxRequest.getName())
                .description(payrollTaxRequest.getDescription())
                .countryCode(payrollTaxRequest.getCountryCode())
                .type(payrollTaxRequest.getType()) // SOCIAL, PATRONAL, IMPOT, AUTRE
                .category(payrollTaxRequest.getCategory()) // Ex: "CNPS", "IRPP", "TAXE_FORMATION"
                .rate(payrollTaxRequest.getRate())
                .rateType(payrollTaxRequest.getRateType()) // PERCENTAGE, FIXED
                .minAmount(payrollTaxRequest.getMinAmount())
                .maxAmount(payrollTaxRequest.getMaxAmount())
                .isActive(payrollTaxRequest.isActive())
                .contributionType(payrollTaxRequest.getContributionType()) // EMPLOYEE, EMPLOYER, BOTH
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        PayrollTax savedTax = payrollTaxRepository.save(payrollTax);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_PAYROLL_TAX",
                "PayrollTax",
                savedTax.getId(),
                null,
                "Taxe de paie créée: " + savedTax.getName(),
                null
        );

        return mapToPayrollTaxResponse(savedTax);
    }

    /**
     * Récupère toutes les taxes de paie avec pagination.
     */
    public Page<PayrollTaxResponse> getAllPayrollTaxes(Pageable pageable) {
        return payrollTaxRepository.findAll(pageable)
                .map(this::mapToPayrollTaxResponse);
    }

    /**
     * Récupère une taxe de paie par son ID.
     */
    public Optional<PayrollTaxResponse> getPayrollTaxById(Long id) {
        return payrollTaxRepository.findById(id)
                .map(this::mapToPayrollTaxResponse);
    }

    /**
     * Récupère les taxes de paie par pays.
     */
    public Page<PayrollTaxResponse> getPayrollTaxesByCountry(String countryCode, Pageable pageable) {
        return payrollTaxRepository.findByCountryCode(countryCode, pageable)
                .map(this::mapToPayrollTaxResponse);
    }

    /**
     * Récupère les taxes de paie par type.
     */
    public Page<PayrollTaxResponse> getPayrollTaxesByType(String type, Pageable pageable) {
        return payrollTaxRepository.findByType(type, pageable)
                .map(this::mapToPayrollTaxResponse);
    }

    /**
     * Met à jour une taxe de paie.
     */
    @Transactional
    public PayrollTaxResponse updatePayrollTax(Long id, PayrollTaxRequest payrollTaxRequest) {
        PayrollTax payrollTax = payrollTaxRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Taxe de paie non trouvée"));

        payrollTax.setName(payrollTaxRequest.getName());
        payrollTax.setDescription(payrollTaxRequest.getDescription());
        payrollTax.setCountryCode(payrollTaxRequest.getCountryCode());
        payrollTax.setType(payrollTaxRequest.getType());
        payrollTax.setCategory(payrollTaxRequest.getCategory());
        payrollTax.setRate(payrollTaxRequest.getRate());
        payrollTax.setRateType(payrollTaxRequest.getRateType());
        payrollTax.setMinAmount(payrollTaxRequest.getMinAmount());
        payrollTax.setMaxAmount(payrollTaxRequest.getMaxAmount());
        payrollTax.setIsActive(payrollTaxRequest.isActive());
        payrollTax.setContributionType(payrollTaxRequest.getContributionType());
        payrollTax.setUpdatedAt(LocalDateTime.now());
        payrollTax.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        PayrollTax updatedTax = payrollTaxRepository.save(payrollTax);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_PAYROLL_TAX",
                "PayrollTax",
                updatedTax.getId(),
                null,
                "Taxe de paie mise à jour: " + updatedTax.getName(),
                null
        );

        return mapToPayrollTaxResponse(updatedTax);
    }

    /**
     * Supprime une taxe de paie.
     */
    @Transactional
    public void deletePayrollTax(Long id) {
        PayrollTax payrollTax = payrollTaxRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Taxe de paie non trouvée"));

        payrollTaxRepository.delete(payrollTax);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_PAYROLL_TAX",
                "PayrollTax",
                id,
                null,
                "Taxe de paie supprimée: " + payrollTax.getName(),
                null
        );
    }

    /**
     * Calcule les montants des taxes pour un salaire donné.
     */
    public Map<String, Double> calculateTaxesForSalary(double salary, String countryCode) {
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue(countryCode);

        Map<String, Double> taxCalculations = new HashMap<>();

        for (PayrollTax tax : taxes) {
            double taxAmount = calculateTaxAmount(salary, tax);
            taxCalculations.put(tax.getName(), taxAmount);
        }

        // Ajouter le salaire net
        double totalTaxes = taxCalculations.values().stream().mapToDouble(Double::doubleValue).sum();
        taxCalculations.put("NET_SALARY", salary - totalTaxes);
        taxCalculations.put("TOTAL_TAXES", totalTaxes);

        return taxCalculations;
    }

    /**
     * Calcule le montant d'une taxe pour un salaire donné.
     */
    private double calculateTaxAmount(double salary, PayrollTax tax) {
        if (tax.getRateType().equals("PERCENTAGE")) {
            return salary * (tax.getRate() / 100);
        } else { // FIXED
            return tax.getRate();
        }
    }

    /**
     * Récupère les taxes de paie actives.
     */
    public List<PayrollTaxResponse> getActivePayrollTaxes() {
        return payrollTaxRepository.findByIsActiveTrue().stream()
                .map(this::mapToPayrollTaxResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les détails des taxes pour une paie.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByPayroll(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new RuntimeException("Paie non trouvée"));

        return payrollTaxDetailRepository.findByPayrollId(payrollId).stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calcule les détails des taxes pour un salaire donné.
     */
    public List<PayrollTaxDetailResponse> calculateTaxDetails(double salary, String countryCode) {
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue(countryCode);

        return taxes.stream()
                .map(tax -> {
                    double taxAmount = calculateTaxAmount(salary, tax);
                    return PayrollTaxDetailResponse.builder()
                            .taxId(tax.getId())
                            .taxName(tax.getName())
                            .taxType(tax.getType())
                            .taxCategory(tax.getCategory())
                            .rate(tax.getRate())
                            .rateType(tax.getRateType())
                            .amount(taxAmount)
                            .contributionType(tax.getContributionType())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère un résumé des détails des taxes pour une paie.
     */
    public Map<String, Object> getTaxDetailsSummaryByPayroll(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        double totalEmployeeContributions = taxDetails.stream()
                .filter(detail -> detail.getContributionType().equals("EMPLOYEE") || detail.getContributionType().equals("BOTH"))
                .mapToDouble(PayrollTaxDetailResponse::getAmount)
                .sum();

        double totalEmployerContributions = taxDetails.stream()
                .filter(detail -> detail.getContributionType().equals("EMPLOYER") || detail.getContributionType().equals("BOTH"))
                .mapToDouble(PayrollTaxDetailResponse::getAmount)
                .sum();

        double totalTaxes = taxDetails.stream()
                .mapToDouble(PayrollTaxDetailResponse::getAmount)
                .sum();

        // Grouper par type de taxe
        Map<String, Double> taxesByType = taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getTaxType,
                        Collectors.summingDouble(PayrollTaxDetailResponse::getAmount)
                ));

        // Grouper par catégorie de taxe
        Map<String, Double> taxesByCategory = taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getTaxCategory,
                        Collectors.summingDouble(PayrollTaxDetailResponse::getAmount)
                ));

        return Map.of(
                "totalEmployeeContributions", totalEmployeeContributions,
                "totalEmployerContributions", totalEmployerContributions,
                "totalTaxes", totalTaxes,
                "taxesByType", taxesByType,
                "taxesByCategory", taxesByCategory,
                "taxDetails", taxDetails
        );
    }

    /**
     * Récupère les détails des taxes par type.
     */
    public Map<String, List<PayrollTaxDetailResponse>> getTaxDetailsByType(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        return taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getTaxType
                ));
    }

    /**
     * Récupère les détails des taxes par contribution (salarié/employeur).
     */
    public Map<String, List<PayrollTaxDetailResponse>> getTaxDetailsByContribution(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        return taxDetails.stream()
                .collect(Collectors.groupingBy(
                        detail -> {
                            if (detail.getContributionType().equals("EMPLOYEE")) {
                                return "EMPLOYEE_CONTRIBUTIONS";
                            } else if (detail.getContributionType().equals("EMPLOYER")) {
                                return "EMPLOYER_CONTRIBUTIONS";
                            } else {
                                return "BOTH_CONTRIBUTIONS";
                            }
                        }
                ));
    }

    /**
     * Recherche des taxes de paie.
     */
    public Page<PayrollTaxResponse> searchPayrollTaxes(String query, Pageable pageable) {
        return payrollTaxRepository.searchByNameOrDescription(query, pageable)
                .map(this::mapToPayrollTaxResponse);
    }

    /**
     * Convertit une entité PayrollTax en PayrollTaxResponse.
     */
    private PayrollTaxResponse mapToPayrollTaxResponse(PayrollTax payrollTax) {
        return PayrollTaxResponse.builder()
                .id(payrollTax.getId())
                .name(payrollTax.getName())
                .description(payrollTax.getDescription())
                .countryCode(payrollTax.getCountryCode())
                .type(payrollTax.getType())
                .category(payrollTax.getCategory())
                .rate(payrollTax.getRate())
                .rateType(payrollTax.getRateType())
                .minAmount(payrollTax.getMinAmount())
                .maxAmount(payrollTax.getMaxAmount())
                .isActive(payrollTax.isActive())
                .contributionType(payrollTax.getContributionType())
                .createdAt(payrollTax.getCreatedAt())
                .createdBy(payrollTax.getCreatedBy())
                .updatedAt(payrollTax.getUpdatedAt())
                .updatedBy(payrollTax.getUpdatedBy())
                .build();
    }

    /**
     * Convertit une entité PayrollTaxDetail en PayrollTaxDetailResponse.
     */
    private PayrollTaxDetailResponse mapToPayrollTaxDetailResponse(PayrollTaxDetail payrollTaxDetail) {
        return PayrollTaxDetailResponse.builder()
                .id(payrollTaxDetail.getId())
                .payrollId(payrollTaxDetail.getPayrollId())
                .taxId(payrollTaxDetail.getTaxId())
                .taxName(payrollTaxDetail.getTaxName())
                .taxType(payrollTaxDetail.getTaxType())
                .taxCategory(payrollTaxDetail.getTaxCategory())
                .rate(payrollTaxDetail.getRate())
                .rateType(payrollTaxDetail.getRateType())
                .amount(payrollTaxDetail.getAmount())
                .contributionType(payrollTaxDetail.getContributionType())
                .build();
    }
}