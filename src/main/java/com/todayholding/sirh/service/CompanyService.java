package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.CompanyRequest;
import com.todayholding.sirh.dto.response.CompanyResponse;
import com.todayholding.sirh.model.Company;
import com.todayholding.sirh.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Crée une nouvelle entreprise.
     */
    @Transactional
    public CompanyResponse createCompany(CompanyRequest companyRequest) {
        Company company = Company.builder()
                .name(companyRequest.getName())
                .code(companyRequest.getCode())
                .description(companyRequest.getDescription())
                .address(companyRequest.getAddress())
                .countryCode(companyRequest.getCountryCode())
                .city(companyRequest.getCity())
                .postalCode(companyRequest.getPostalCode())
                .phone(companyRequest.getPhone())
                .email(companyRequest.getEmail())
                .website(companyRequest.getWebsite())
                .industry(companyRequest.getIndustry())
                .currency(companyRequest.getCurrency())
                .employeeCount(companyRequest.getEmployeeCount())
                .registrationNumber(companyRequest.getRegistrationNumber())
                .vatNumber(companyRequest.getVatNumber())
                .isActive(companyRequest.isActive())
                .logoUrl(companyRequest.getLogoUrl())
                .slogan(companyRequest.getSlogan())
                .createdAt(LocalDateTime.now())
                .createdBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"))
                .build();

        // Désactiver les autres entreprises si cette entreprise est activée
        if (company.isActive()) {
            companyRepository.deactivateAllCompanies();
        }

        Company savedCompany = companyRepository.save(company);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "CREATE_COMPANY",
                "Company",
                savedCompany.getId(),
                null,
                "Entreprise créée: " + savedCompany.getName(),
                null
        );

        return mapToCompanyResponse(savedCompany);
    }

    /**
     * Récupère toutes les entreprises.
     */
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(this::mapToCompanyResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère une entreprise par son ID.
     */
    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));
        return mapToCompanyResponse(company);
    }

    /**
     * Récupère l'entreprise active.
     */
    public CompanyResponse getActiveCompany() {
        Company company = companyRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("Aucune entreprise active trouvée"));
        return mapToCompanyResponse(company);
    }

    /**
     * Met à jour une entreprise.
     */
    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest companyRequest) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));

        company.setName(companyRequest.getName());
        company.setCode(companyRequest.getCode());
        company.setDescription(companyRequest.getDescription());
        company.setAddress(companyRequest.getAddress());
        company.setCountryCode(companyRequest.getCountryCode());
        company.setCity(companyRequest.getCity());
        company.setPostalCode(companyRequest.getPostalCode());
        company.setPhone(companyRequest.getPhone());
        company.setEmail(companyRequest.getEmail());
        company.setWebsite(companyRequest.getWebsite());
        company.setIndustry(companyRequest.getIndustry());
        company.setCurrency(companyRequest.getCurrency());
        company.setEmployeeCount(companyRequest.getEmployeeCount());
        company.setRegistrationNumber(companyRequest.getRegistrationNumber());
        company.setVatNumber(companyRequest.getVatNumber());
        company.setIsActive(companyRequest.isActive());
        company.setLogoUrl(companyRequest.getLogoUrl());
        company.setSlogan(companyRequest.getSlogan());
        company.setUpdatedAt(LocalDateTime.now());
        company.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        // Désactiver les autres entreprises si cette entreprise est activée
        if (company.isActive()) {
            companyRepository.deactivateAllCompaniesExcept(id);
        }

        Company updatedCompany = companyRepository.save(company);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "UPDATE_COMPANY",
                "Company",
                updatedCompany.getId(),
                null,
                "Entreprise mise à jour: " + updatedCompany.getName(),
                null
        );

        return mapToCompanyResponse(updatedCompany);
    }

    /**
     * Active une entreprise.
     */
    @Transactional
    public CompanyResponse activateCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));

        // Désactiver toutes les autres entreprises
        companyRepository.deactivateAllCompanies();

        company.setActive(true);
        company.setUpdatedAt(LocalDateTime.now());
        company.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Company updatedCompany = companyRepository.save(company);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "ACTIVATE_COMPANY",
                "Company",
                updatedCompany.getId(),
                null,
                "Entreprise activée: " + updatedCompany.getName(),
                null
        );

        return mapToCompanyResponse(updatedCompany);
    }

    /**
     * Désactive une entreprise.
     */
    @Transactional
    public CompanyResponse deactivateCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entreprise non trouvée"));

        company.setActive(false);
        company.setUpdatedAt(LocalDateTime.now());
        company.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("SYSTEM"));

        Company updatedCompany = companyRepository.save(company);

        auditLogService.logAction(
                SecurityUtils.getCurrentUsername().orElse("SYSTEM"),
                "DEACTIVATE_COMPANY",
                "Company",
                updatedCompany.getId(),
                null,
                "Entreprise désactivée: " + updatedCompany.getName(),
                null
        );

        return mapToCompanyResponse(updatedCompany);
    }

    /**
     * Convertit une entité Company en CompanyResponse.
     */
    private CompanyResponse mapToCompanyResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .code(company.getCode())
                .description(company.getDescription())
                .address(company.getAddress())
                .countryCode(company.getCountryCode())
                .city(company.getCity())
                .postalCode(company.getPostalCode())
                .phone(company.getPhone())
                .email(company.getEmail())
                .website(company.getWebsite())
                .industry(company.getIndustry())
                .currency(company.getCurrency())
                .employeeCount(company.getEmployeeCount())
                .registrationNumber(company.getRegistrationNumber())
                .vatNumber(company.getVatNumber())
                .isActive(company.isActive())
                .logoUrl(company.getLogoUrl())
                .slogan(company.getSlogan())
                .createdAt(company.getCreatedAt())
                .createdBy(company.getCreatedBy())
                .updatedAt(company.getUpdatedAt())
                .updatedBy(company.getUpdatedBy())
                .build();
    }
}