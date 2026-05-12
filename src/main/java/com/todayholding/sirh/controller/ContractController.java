package com.todayholding.sirh.controller;


import com.todayholding.sirh.dto.request.ContractRequest;
import com.todayholding.sirh.dto.response.ApiResponse;
import com.todayholding.sirh.dto.response.ContractResponse;
import com.todayholding.sirh.service.AuditLogService;
import com.todayholding.sirh.service.ContractService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {
    @Autowired
    private ContractService contractService;

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ContractResponse>> createContract(
            @Valid @RequestBody ContractRequest contractRequest,
            HttpServletRequest request) {
        ContractResponse contractResponse = contractService.createContract(contractRequest);
        auditLogService.logAction(
                request.getUserPrincipal().getName(),
                "CREATE_CONTRACT",
                "Contract",
                contractResponse.getId(),
                null,
                "Contrat créé: " + contractResponse.getContractNumber(),
                request
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Contrat créé avec succès.", contractResponse));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER')")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getAllContracts() {
        List<ContractResponse> contracts = contractService.getAllContracts();
        return ResponseEntity.ok(new ApiResponse<>(true, "Liste des contrats récupérée avec succès.", contracts));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<ContractResponse>> getContractById(@PathVariable Long id) {
        return contractService.getContractById(id)
                .map(contract -> ResponseEntity.ok(new ApiResponse<>(true, "Contrat trouvé.", contract)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH') or hasRole('PERSONNEL_MANAGER') or hasRole('EMPLOYE')")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractsByEmployeeId(@PathVariable Long employeeId) {
        List<ContractResponse> contracts = contractService.getContractsByEmployeeId(employeeId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Contrats de l'employé récupérés avec succès.", contracts));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH') or hasRole('RH')")
    public ResponseEntity<ApiResponse<ContractResponse>> updateContract(
            @PathVariable Long id,
            @Valid @RequestBody ContractRequest contractRequest,
            HttpServletRequest request) {
        ContractResponse contractResponse = contractService.updateContract(id, contractRequest);
        auditLogService.logAction(
                request.getUserPrincipal().getName(),
                "UPDATE_CONTRACT",
                "Contract",
                contractResponse.getId(),
                null,
                "Contrat mis à jour: " + contractResponse.getContractNumber(),
                request
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Contrat mis à jour avec succès.", contractResponse));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN_GENERAL') or hasRole('ADMIN') or hasRole('DRH')")
    public ResponseEntity<ApiResponse<Void>> deleteContract(@PathVariable Long id, HttpServletRequest request) {
        contractService.deleteContract(id);
        auditLogService.logAction(
                request.getUserPrincipal().getName(),
                "DELETE_CONTRACT",
                "Contract",
                id,
                null,
                "Contrat supprimé avec l'ID: " + id,
                request
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Contrat supprimé avec succès.", null));
    }
}