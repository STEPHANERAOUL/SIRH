package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.ContractRequest;
import com.todayholding.sirh.dto.response.ContractResponse;
import com.todayholding.sirh.model.*;
import com.todayholding.sirh.repository.ContractRepository;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.DocumentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ContractService {
    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DocumentService documentService;

    @Transactional
    public ContractResponse createContract(ContractRequest contractRequest, MultipartFile signatureFile) throws IOException {
        Employee employee = employeeRepository.findById(contractRequest.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // Vérifier qu'aucun contrat actif n'existe déjà pour cet employé
        Optional<Contract> activeContract = contractRepository.findByEmployeeIdAndIsActiveTrue(employee.getId());
        if (activeContract.isPresent()) {
            throw new RuntimeException("Un contrat actif existe déjà pour cet employé");
        }

        Contract contract = modelMapper.map(contractRequest, Contract.class);
        contract.setEmployee(employee);

        // Si aucun numéro de contrat n'est fourni, en générer un
        if (contract.getContractNumber() == null || contract.getContractNumber().isEmpty()) {
            contract.setContractNumber(generateContractNumber());
        }

        // Définir la date de fin pour les CDD
        if (contract.getType() == ContractType.CDD && contract.getEndDate() == null) {
            contract.setEndDate(contract.getStartDate().plusYears(1)); // Par défaut 1 an
        }

        Contract savedContract = contractRepository.save(contract);

        // Traiter la signature électronique
        if (signatureFile != null && !signatureFile.isEmpty()) {
            String fileName = "signature_" + savedContract.getId() + "_" + signatureFile.getOriginalFilename();
            String filePath = "/uploads/signatures/" + fileName;

            // Sauvegarder le fichier (en production, utiliser FileStorageService)
            // documentService.uploadDocument(...);

            Document document = new Document();
            document.setName(fileName);
            document.setOriginalFileName(signatureFile.getOriginalFilename());
            document.setType(signatureFile.getContentType());
            document.setCategory("CONTRAT_SIGNATURE");
            document.setFileSize(signatureFile.getSize());
            document.setFilePath(filePath);
            document.setStorageType("LOCAL");
            document.setEmployee(employee);
            document.setUploadedAt(LocalDate.now().atStartOfDay());
            document.setUploadedBy("SYSTEM");

            documentRepository.save(document);
            savedContract.setSignatureDocument(document);
            contractRepository.save(savedContract);
        }

        return mapToContractResponse(savedContract);
    }

    public List<ContractResponse> getAllContracts() {
        return contractRepository.findAll().stream()
                .map(this::mapToContractResponse)
                .collect(Collectors.toList());
    }

    public Optional<ContractResponse> getContractById(Long id) {
        return contractRepository.findById(id)
                .map(this::mapToContractResponse);
    }

    public List<ContractResponse> getContractsByEmployeeId(Long employeeId) {
        return contractRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToContractResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getActiveContracts() {
        return contractRepository.findByIsActiveTrue().stream()
                .map(this::mapToContractResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getExpiringContracts(int days) {
        LocalDate today = LocalDate.now();
        LocalDate expiryThreshold = today.plusDays(days);

        return contractRepository.findByEndDateBetweenAndIsActiveTrue(today, expiryThreshold).stream()
                .map(this::mapToContractResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ContractResponse updateContract(Long id, ContractRequest contractRequest) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        modelMapper.map(contractRequest, contract);
        Contract updatedContract = contractRepository.save(contract);
        return mapToContractResponse(updatedContract);
    }

    @Transactional
    public void deleteContract(Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        contractRepository.delete(contract);
    }

    @Transactional
    public ContractResponse signContract(Long id, MultipartFile signatureFile) throws IOException {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        if (signatureFile != null && !signatureFile.isEmpty()) {
            String fileName = "signature_" + contract.getId() + "_" + signatureFile.getOriginalFilename();
            String filePath = "/uploads/signatures/" + fileName;

            Document document = new Document();
            document.setName(fileName);
            document.setOriginalFileName(signatureFile.getOriginalFilename());
            document.setType(signatureFile.getContentType());
            document.setCategory("CONTRAT_SIGNATURE");
            document.setFileSize(signatureFile.getSize());
            document.setFilePath(filePath);
            document.setStorageType("LOCAL");
            document.setEmployee(contract.getEmployee());
            document.setUploadedAt(LocalDate.now().atStartOfDay());
            document.setUploadedBy("SYSTEM");

            documentRepository.save(document);
            contract.setSignatureDocument(document);
            contract.setStatus(ContractStatus.SIGNE);
            contract.setIsActive(true);
        }

        Contract updatedContract = contractRepository.save(contract);
        return mapToContractResponse(updatedContract);
    }

    @Transactional
    public ContractResponse activateContract(Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        // Désactiver les autres contrats de l'employé
        List<Contract> otherContracts = contractRepository.findByEmployeeIdAndIdNot(contract.getEmployee().getId(), id);
        otherContracts.forEach(c -> c.setIsActive(false));
        contractRepository.saveAll(otherContracts);

        contract.setIsActive(true);
        contract.setStatus(ContractStatus.ACTIF);
        Contract updatedContract = contractRepository.save(contract);
        return mapToContractResponse(updatedContract);
    }

    @Transactional
    public ContractResponse expireContract(Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        contract.setIsActive(false);
        contract.setStatus(ContractStatus.EXPIRE);
        Contract updatedContract = contractRepository.save(contract);
        return mapToContractResponse(updatedContract);
    }

    private String generateContractNumber() {
        String prefix = "CTR-" + LocalDate.now().getYear() + "-";
        long count = contractRepository.count() + 1;
        return prefix + String.format("%05d", count);
    }

    private ContractResponse mapToContractResponse(Contract contract) {
        ContractResponse response = modelMapper.map(contract, ContractResponse.class);
        if (contract.getEmployee() != null) {
            response.setEmployeeId(contract.getEmployee().getId());
            response.setEmployeeMatricule(contract.getEmployee().getMatricule());
            response.setEmployeeName(contract.getEmployee().getFirstName() + " " + contract.getEmployee().getLastName());
        }
        if (contract.getSignatureDocument() != null) {
            response.setSignatureDocumentId(contract.getSignatureDocument().getId());
            response.setSignatureDocumentUrl(contract.getSignatureDocument().getFileUrl());
        }
        return response;
    }
}