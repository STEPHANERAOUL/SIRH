package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.PayrollTaxDetailRequest;
import com.todayholding.sirh.dto.response.PayrollTaxDetailResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des détails des taxes de paie.
 * Permet de calculer, appliquer et gérer les détails des taxes pour chaque bulletin de paie.
 */
@Service
public class PayrollTaxDetailService {

    @Autowired
    private PayrollTaxDetailRepository payrollTaxDetailRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private PayrollTaxRepository payrollTaxRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Calcule et enregistre les détails des taxes pour une paie.
     * @param payrollId ID de la paie.
     * @return Liste des détails des taxes calculés.
     */
    @Transactional
    public List<PayrollTaxDetailResponse> calculateAndSaveTaxDetails(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new RuntimeException("Paie non trouvée"));

        Employee employee = employeeRepository.findById(payroll.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // Récupérer les taxes applicables pour le pays de l'employé
        String countryCode = employee.getCountryCode() != null ? employee.getCountryCode() : "CM";
        List<PayrollTax> taxes = payrollTaxRepository.findByCountryCodeAndIsActiveTrue(countryCode);

        // Supprimer les anciens détails des taxes pour cette paie
        payrollTaxDetailRepository.deleteByPayrollId(payrollId);

        // Calculer les détails des taxes pour chaque taxe applicable
        List<PayrollTaxDetail> taxDetails = new ArrayList<>();
        for (PayrollTax tax : taxes) {
            double taxAmount = calculateTaxAmount(payroll.getGrossSalary(), tax);
            PayrollTaxDetail detail = PayrollTaxDetail.builder()
                    .payrollId(payrollId)
                    .taxId(tax.getId())
                    .taxName(tax.getName())
                    .taxType(tax.getType())
                    .taxCategory(tax.getCategory())
                    .rate(tax.getRate())
                    .rateType(tax.getRateType())
                    .amount(taxAmount)
                    .contributionType(tax.getContributionType())
                    .createdAt(LocalDateTime.now())
                    .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                    .build();
            taxDetails.add(detail);
        }

        // Sauvegarder les détails des taxes
        List<PayrollTaxDetail> savedDetails = payrollTaxDetailRepository.saveAll(taxDetails);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CALCULATE_AND_SAVE_TAX_DETAILS",
                "PayrollTaxDetail",
                null,
                null,
                "Détails des taxes calculés et enregistrés pour la paie " + payrollId,
                null
        );

        return savedDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calcule le montant d'une taxe pour un salaire brut donné.
     * @param grossSalary Salaire brut.
     * @param tax Taxe à calculer.
     * @return Montant de la taxe.
     */
    private double calculateTaxAmount(double grossSalary, PayrollTax tax) {
        if (tax.getRateType().equals("PERCENTAGE")) {
            return grossSalary * (tax.getRate() / 100);
        } else { // FIXED
            return tax.getRate();
        }
    }

    /**
     * Récupère les détails des taxes pour une paie.
     * @param payrollId ID de la paie.
     * @return Liste des détails des taxes.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByPayroll(Long payrollId) {
        return payrollTaxDetailRepository.findByPayrollId(payrollId).stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les détails des taxes pour un employé et une période.
     * @param employeeId ID de l'employé.
     * @param startDate Date de début (optionnelle).
     * @param endDate Date de fin (optionnelle).
     * @return Liste des détails des taxes.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByEmployee(
            Long employeeId, LocalDateTime startDate, LocalDateTime endDate) {

        List<Payroll> payrolls;
        if (startDate != null && endDate != null) {
            payrolls = payrollRepository.findByEmployeeIdAndCreatedAtBetween(
                    employeeId, startDate, endDate);
        } else {
            payrolls = payrollRepository.findByEmployeeId(employeeId);
        }

        List<PayrollTaxDetail> taxDetails = payrollTaxDetailRepository.findByPayrollIdIn(
                payrolls.stream().map(Payroll::getId).collect(Collectors.toList())
        );

        return taxDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les détails des taxes par type de contribution.
     * @param payrollId ID de la paie.
     * @return Map avec les détails des taxes groupés par type de contribution.
     */
    public Map<String, List<PayrollTaxDetailResponse>> getTaxDetailsByContributionType(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        return taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getContributionType
                ));
    }

    /**
     * Récupère les détails des taxes par type de taxe.
     * @param payrollId ID de la paie.
     * @return Map avec les détails des taxes groupés par type de taxe.
     */
    public Map<String, List<PayrollTaxDetailResponse>> getTaxDetailsByTaxType(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        return taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getTaxType
                ));
    }

    /**
     * Récupère les détails des taxes par catégorie de taxe.
     * @param payrollId ID de la paie.
     * @return Map avec les détails des taxes groupés par catégorie de taxe.
     */
    public Map<String, List<PayrollTaxDetailResponse>> getTaxDetailsByTaxCategory(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        return taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetailResponse::getTaxCategory
                ));
    }

    /**
     * Récupère un résumé des détails des taxes pour une paie.
     * @param payrollId ID de la paie.
     * @return Map avec les statistiques des détails des taxes.
     */
    public Map<String, Object> getTaxDetailsSummaryByPayroll(Long payrollId) {
        List<PayrollTaxDetail> taxDetails = payrollTaxDetailRepository.findByPayrollId(payrollId);

        double totalEmployeeContributions = taxDetails.stream()
                .filter(detail -> detail.getContributionType().equals("EMPLOYEE") ||
                        detail.getContributionType().equals("BOTH"))
                .mapToDouble(PayrollTaxDetail::getAmount)
                .sum();

        double totalEmployerContributions = taxDetails.stream()
                .filter(detail -> detail.getContributionType().equals("EMPLOYER") ||
                        detail.getContributionType().equals("BOTH"))
                .mapToDouble(PayrollTaxDetail::getAmount)
                .sum();

        double totalTaxes = taxDetails.stream()
                .mapToDouble(PayrollTaxDetail::getAmount)
                .sum();

        // Grouper par type de taxe
        Map<String, Double> taxesByType = taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetail::getTaxType,
                        Collectors.summingDouble(PayrollTaxDetail::getAmount)
                ));

        // Grouper par catégorie de taxe
        Map<String, Double> taxesByCategory = taxDetails.stream()
                .collect(Collectors.groupingBy(
                        PayrollTaxDetail::getTaxCategory,
                        Collectors.summingDouble(PayrollTaxDetail::getAmount)
                ));

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalEmployeeContributions", totalEmployeeContributions);
        summary.put("totalEmployerContributions", totalEmployerContributions);
        summary.put("totalTaxes", totalTaxes);
        summary.put("taxesByType", taxesByType);
        summary.put("taxesByCategory", taxesByCategory);
        summary.put("taxDetails", taxDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList()));

        return summary;
    }

    /**
     * Met à jour un détail de taxe pour une paie.
     * @param id ID du détail de taxe.
     * @param payrollTaxDetailRequest Requête contenant les nouveaux détails.
     * @return Réponse avec les détails du détail de taxe mis à jour.
     */
    @Transactional
    public PayrollTaxDetailResponse updateTaxDetail(Long id, PayrollTaxDetailRequest payrollTaxDetailRequest) {
        PayrollTaxDetail taxDetail = payrollTaxDetailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Détail de taxe non trouvé"));

        taxDetail.setAmount(payrollTaxDetailRequest.getAmount());
        taxDetail.setUpdatedAt(LocalDateTime.now());
        taxDetail.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        PayrollTaxDetail updatedTaxDetail = payrollTaxDetailRepository.save(taxDetail);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_TAX_DETAIL",
                "PayrollTaxDetail",
                updatedTaxDetail.getId(),
                null,
                "Détail de taxe mis à jour: " + updatedTaxDetail.getTaxName(),
                null
        );

        return mapToPayrollTaxDetailResponse(updatedTaxDetail);
    }

    /**
     * Supprime un détail de taxe.
     * @param id ID du détail de taxe à supprimer.
     */
    @Transactional
    public void deleteTaxDetail(Long id) {
        PayrollTaxDetail taxDetail = payrollTaxDetailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Détail de taxe non trouvé"));

        payrollTaxDetailRepository.delete(taxDetail);

        // Journaliser l'action
        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_TAX_DETAIL",
                "PayrollTaxDetail",
                id,
                null,
                "Détail de taxe supprimé: " + taxDetail.getTaxName(),
                null
        );
    }

    /**
     * Récupère les détails des taxes par type de contribution et période.
     * @param contributionType Type de contribution (EMPLOYEE, EMPLOYER, BOTH).
     * @param startDate Date de début (optionnelle).
     * @param endDate Date de fin (optionnelle).
     * @return Liste des détails des taxes.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByContributionTypeAndPeriod(
            String contributionType, LocalDateTime startDate, LocalDateTime endDate) {

        List<PayrollTaxDetail> taxDetails;
        if (startDate != null && endDate != null) {
            taxDetails = payrollTaxDetailRepository.findByContributionTypeAndCreatedAtBetween(
                    contributionType, startDate, endDate);
        } else {
            taxDetails = payrollTaxDetailRepository.findByContributionType(contributionType);
        }

        return taxDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les détails des taxes par type de taxe et période.
     * @param taxType Type de taxe.
     * @param startDate Date de début (optionnelle).
     * @param endDate Date de fin (optionnelle).
     * @return Liste des détails des taxes.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByTaxTypeAndPeriod(
            String taxType, LocalDateTime startDate, LocalDateTime endDate) {

        List<PayrollTaxDetail> taxDetails;
        if (startDate != null && endDate != null) {
            taxDetails = payrollTaxDetailRepository.findByTaxTypeAndCreatedAtBetween(
                    taxType, startDate, endDate);
        } else {
            taxDetails = payrollTaxDetailRepository.findByTaxType(taxType);
        }

        return taxDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les détails des taxes par catégorie de taxe et période.
     * @param taxCategory Catégorie de taxe.
     * @param startDate Date de début (optionnelle).
     * @param endDate Date de fin (optionnelle).
     * @return Liste des détails des taxes.
     */
    public List<PayrollTaxDetailResponse> getTaxDetailsByTaxCategoryAndPeriod(
            String taxCategory, LocalDateTime startDate, LocalDateTime endDate) {

        List<PayrollTaxDetail> taxDetails;
        if (startDate != null && endDate != null) {
            taxDetails = payrollTaxDetailRepository.findByTaxCategoryAndCreatedAtBetween(
                    taxCategory, startDate, endDate);
        } else {
            taxDetails = payrollTaxDetailRepository.findByTaxCategory(taxCategory);
        }

        return taxDetails.stream()
                .map(this::mapToPayrollTaxDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Exporte les détails des taxes pour une paie au format CSV.
     * @param payrollId ID de la paie.
     * @return Contenu CSV des détails des taxes.
     */
    public String exportTaxDetailsToCsv(Long payrollId) {
        List<PayrollTaxDetailResponse> taxDetails = getTaxDetailsByPayroll(payrollId);

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Nom de la Taxe,Type,Catégorie,Taux,Type de Taux,Montant,Type de Contribution,Date de Création\n");

        for (PayrollTaxDetailResponse detail : taxDetails) {
            csv.append(String.format(
                    "%d,\"%s\",\"%s\",\"%s\",%f,\"%s\",%f,\"%s\",\"%s\"\n",
                    detail.getId(),
                    detail.getTaxName(),
                    detail.getTaxType(),
                    detail.getTaxCategory(),
                    detail.getRate(),
                    detail.getRateType(),
                    detail.getAmount(),
                    detail.getContributionType(),
                    detail.getCreatedAt()
            ));
        }

        return csv.toString();
    }

    /**
     * Convertit une entité PayrollTaxDetail en PayrollTaxDetailResponse.
     */
    private PayrollTaxDetailResponse mapToPayrollTaxDetailResponse(PayrollTaxDetail taxDetail) {
        return PayrollTaxDetailResponse.builder()
                .id(taxDetail.getId())
                .payrollId(taxDetail.getPayrollId())
                .taxId(taxDetail.getTaxId())
                .taxName(taxDetail.getTaxName())
                .taxType(taxDetail.getTaxType())
                .taxCategory(taxDetail.getTaxCategory())
                .rate(taxDetail.getRate())
                .rateType(taxDetail.getRateType())
                .amount(taxDetail.getAmount())
                .contributionType(taxDetail.getContributionType())
                .createdAt(taxDetail.getCreatedAt())
                .createdBy(taxDetail.getCreatedBy())
                .updatedAt(taxDetail.getUpdatedAt())
                .updatedBy(taxDetail.getUpdatedBy())
                .build();
    }
}
