package com.todayholding.sirh.service;


import com.todayholding.sirh.dto.request.BankDetailsRequest;
import com.todayholding.sirh.dto.response.BankDetailsResponse;
import com.todayholding.sirh.model.BankDetails;
import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.repository.BankDetailsRepository;
import com.todayholding.sirh.repository.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BankService {
    @Autowired
    private BankDetailsRepository bankDetailsRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public BankDetailsResponse createBankDetails(BankDetailsRequest bankDetailsRequest) {
        Employee employee = employeeRepository.findById(bankDetailsRequest.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (bankDetailsRequest.isPrimary()) {
            disableOtherPrimaryAccounts(employee.getId());
        }

        BankDetails bankDetails = modelMapper.map(bankDetailsRequest, BankDetails.class);
        bankDetails.setEmployee(employee);
        bankDetails.setIsActive(true);

        BankDetails savedDetails = bankDetailsRepository.save(bankDetails);
        return mapToBankDetailsResponse(savedDetails);
    }

    public List<BankDetailsResponse> getBankDetailsByEmployeeId(Long employeeId) {
        return bankDetailsRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToBankDetailsResponse)
                .collect(Collectors.toList());
    }

    public Optional<BankDetailsResponse> getPrimaryBankDetailsByEmployeeId(Long employeeId) {
        return bankDetailsRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId)
                .map(this::mapToBankDetailsResponse);
    }

    @Transactional
    public BankDetailsResponse updateBankDetails(Long id, BankDetailsRequest bankDetailsRequest) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank details not found"));

        if (bankDetailsRequest.isPrimary() && !bankDetails.isPrimary()) {
            disableOtherPrimaryAccounts(bankDetails.getEmployee().getId());
        }

        modelMapper.map(bankDetailsRequest, bankDetails);
        BankDetails updatedDetails = bankDetailsRepository.save(bankDetails);
        return mapToBankDetailsResponse(updatedDetails);
    }

    @Transactional
    public void deleteBankDetails(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank details not found"));
        bankDetailsRepository.delete(bankDetails);
    }

    @Transactional
    public void setPrimaryBankDetails(Long id) {
        BankDetails bankDetails = bankDetailsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank details not found"));

        disableOtherPrimaryAccounts(bankDetails.getEmployee().getId());
        bankDetails.setIsPrimary(true);
        bankDetailsRepository.save(bankDetails);
    }

    private void disableOtherPrimaryAccounts(Long employeeId) {
        List<BankDetails> primaryAccounts = bankDetailsRepository.findByEmployeeIdAndIsPrimaryTrue(employeeId);
        primaryAccounts.forEach(account -> account.setIsPrimary(false));
        bankDetailsRepository.saveAll(primaryAccounts);
    }

    private BankDetailsResponse mapToBankDetailsResponse(BankDetails bankDetails) {
        BankDetailsResponse response = modelMapper.map(bankDetails, BankDetailsResponse.class);
        if (bankDetails.getEmployee() != null) {
            response.setEmployeeId(bankDetails.getEmployee().getId());
            response.setEmployeeMatricule(bankDetails.getEmployee().getMatricule());
            response.setEmployeeName(bankDetails.getEmployee().getFirstName() + " " + bankDetails.getEmployee().getLastName());
        }
        return response;
    }
}