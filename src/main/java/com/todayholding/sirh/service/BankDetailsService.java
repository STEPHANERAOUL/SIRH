package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.BankDetailsRequest;
import com.todayholding.sirh.dto.response.BankDetailsResponse;
import com.todayholding.sirh.model.BankDetails;
import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.repository.BankDetailsRepository;
import com.todayholding.sirh.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BankDetailsService {

    @Autowired
    private BankDetailsRepository bankDetailsRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Crée de nouvelles coordonnées bancaires pour un employé.
     */
    @Transactional
    public BankDetailsResponse createBankDetails(BankDetailsRequest bankDetailsRequest, String createdBy) {
        Employee employee = employeeRepository.findById(bankDetailsRequest.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // Si c'est la première coordonnée bancaire, la marquer comme principale
        if (bankDetailsRepository.countByEmployeeId(bankDetailsRequest.getEmployeeId()) == 0) {
            bankDetailsRequest.setPrimary(true);
        }

        BankDetails bankDetails = BankDetails.builder()
                .employeeId(bankDetailsRequest.getEmployeeId())
                .bankName(bankDetailsRequest.getBankName())
                .bankCode(bankDetailsRequest.getBankCode())
                .accountNumber(bankDetailsRequest.getAccountNumber())
                .iban(bankDetailsRequest.getIban())
                .swiftBic(bankDetailsRequest.getSwiftBic())
                .accountHolderName(bankDetailsRequest.getAccountHolderName())
                .accountType(bankDetailsRequest.getAccountType())
                .isPrimary(bankDetailsRequest.isPrimary())
                .description(bankDetailsRequest.getDescription())
                .countryCode(bankDetailsRequest.getCountryCode())
                .currency(bankDetailsRequest.getCurrency())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        BankDetails savedBankDetails = bankDetailsRepository.save(bankDetails);

        auditLogService.logAction(
                createdBy,
                "CREATE_BANK_DETAILS",
                "BankDetails",
                savedBankDetails.getId(),
                null,
                "Coordonnées bancaires créées pour l'employé " + employee.getMatricule(),
                null
        );

        return mapToBankDetailsResponse(savedBankDetails, employee);
    }

    /**
     * Récupère toutes les coordonnées bancaires.
     */
    public List<BankDetailsResponse> getAllBankDetails() {
        return bankDetailsRepository.findAll().stream()
                .map(bankDetails -> {
                    Employee employee = employeeRepository.findById(bankDetails.getEmployeeId())
                            .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
                    return mapToBankDetailsResponse(bankDetails, employee);
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère les coordonnées bancaires par ID.
     */
    public BankDetailsResponse getBankDetailsById(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

        Employee employee = employeeRepository.findById(bankDetails.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        return mapToBankDetailsResponse(bankDetails, employee);
    }

    /**
     * Récupère les coordonnées bancaires par employé.
     */
    public List<BankDetailsResponse> getBankDetailsByEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        return bankDetailsRepository.findByEmployeeId(employeeId).stream()
                .map(bankDetails -> mapToBankDetailsResponse(bankDetails, employee))
                .collect(Collectors.toList());
    }

    /**
     * Récupère les coordonnées bancaires principales d'un employé.
     */
    public BankDetailsResponse getPrimaryBankDetailsByEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        return bankDetailsRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId)
                .map(bankDetails -> mapToBankDetailsResponse(bankDetails, employee))
                .orElseThrow(() -> new RuntimeException("Aucune coordonnée bancaire principale trouvée"));
    }

    /**
     * Met à jour des coordonnées bancaires.
     */
    @Transactional
    public BankDetailsResponse updateBankDetails(Long id, BankDetailsRequest bankDetailsRequest) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

        bankDetails.setBankName(bankDetailsRequest.getBankName());
        bankDetails.setBankCode(bankDetailsRequest.getBankCode());
        bankDetails.setAccountNumber(bankDetailsRequest.getAccountNumber());
        bankDetails.setIban(bankDetailsRequest.getIban());
        bankDetails.setSwiftBic(bankDetailsRequest.getSwiftBic());
        bankDetails.setAccountHolderName(bankDetailsRequest.getAccountHolderName());
        bankDetails.setAccountType(bankDetailsRequest.getAccountType());
        bankDetails.setDescription(bankDetailsRequest.getDescription());
        bankDetails.setCountryCode(bankDetailsRequest.getCountryCode());
        bankDetails.setCurrency(bankDetailsRequest.getCurrency());
        bankDetails.setUpdatedAt(LocalDateTime.now());
        bankDetails.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        BankDetails updatedBankDetails = bankDetailsRepository.save(bankDetails);

        Employee employee = employeeRepository.findById(updatedBankDetails.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_BANK_DETAILS",
                "BankDetails",
                updatedBankDetails.getId(),
                null,
                "Coordonnées bancaires mises à jour: " + updatedBankDetails.getId(),
                null
        );

        return mapToBankDetailsResponse(updatedBankDetails, employee);
    }

    /**
     * Supprime des coordonnées bancaires.
     */
    @Transactional
    public void deleteBankDetails(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

        bankDetailsRepository.delete(bankDetails);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DELETE_BANK_DETAILS",
                "BankDetails",
                id,
                null,
                "Coordonnées bancaires supprimées: " + bankDetails.getAccountNumber(),
                null
        );
    }

    /**
     * Définit des coordonnées bancaires comme principales.
     */
    @Transactional
    public BankDetailsResponse setPrimaryBankDetails(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

        // Désactiver les autres coordonnées bancaires principales de l'employé
        bankDetailsRepository.setAllNonPrimaryForEmployee(bankDetails.getEmployeeId());

        // Marquer cette coordonnée comme principale
        bankDetails.setPrimary(true);
        bankDetails.setUpdatedAt(LocalDateTime.now());
        bankDetails.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        BankDetails updatedBankDetails = bankDetailsRepository.save(bankDetails);

        Employee employee = employeeRepository.findById(updatedBankDetails.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "SET_PRIMARY_BANK_DETAILS",
                "BankDetails",
                updatedBankDetails.getId(),
                null,
                "Coordonnées bancaires définies comme principales: " + updatedBankDetails.getAccountNumber(),
                null
        );

        return mapToBankDetailsResponse(updatedBankDetails, employee);
    }

    /**
     * Active ou désactive des coordonnées bancaires.
     */
    @Transactional
    public BankDetailsResponse toggleBankDetailsActiveStatus(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coordonnées bancaires non trouvées"));

        bankDetails.setActive(!bankDetails.isActive());
        bankDetails.setUpdatedAt(LocalDateTime.now());
        bankDetails.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        BankDetails updatedBankDetails = bankDetailsRepository.save(bankDetails);

        Employee employee = employeeRepository.findById(updatedBankDetails.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                bankDetails.isActive() ? "ACTIVATE_BANK_DETAILS" : "DEACTIVATE_BANK_DETAILS",
                "BankDetails",
                updatedBankDetails.getId(),
                null,
                "Coordonnées bancaires " + (bankDetails.isActive() ? "activées" : "désactivées") + ": " + updatedBankDetails.getAccountNumber(),
                null
        );

        return mapToBankDetailsResponse(updatedBankDetails, employee);
    }

    /**
     * Convertit une entité BankDetails en BankDetailsResponse.
     */
    private BankDetailsResponse mapToBankDetailsResponse(BankDetails bankDetails, Employee employee) {
        return BankDetailsResponse.builder()
                .id(bankDetails.getId())
                .employeeId(bankDetails.getEmployeeId())
                .employeeMatricule(employee.getMatricule())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .bankName(bankDetails.getBankName())
                .bankCode(bankDetails.getBankCode())
                .accountNumber(bankDetails.getAccountNumber())
                .iban(bankDetails.getIban())
                .swiftBic(bankDetails.getSwiftBic())
                .accountHolderName(bankDetails.getAccountHolderName())
                .accountType(bankDetails.getAccountType())
                .isPrimary(bankDetails.isPrimary())
                .description(bankDetails.getDescription())
                .countryCode(bankDetails.getCountryCode())
                .currency(bankDetails.getCurrency())
                .isActive(bankDetails.isActive())
                .createdAt(bankDetails.getCreatedAt())
                .createdBy(bankDetails.getCreatedBy())
                .updatedAt(bankDetails.getUpdatedAt())
                .updatedBy(bankDetails.getUpdatedBy())
                .build();
    }
}