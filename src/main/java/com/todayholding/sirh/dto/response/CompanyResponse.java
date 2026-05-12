package com.todayholding.sirh.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String address;
    private String countryCode;
    private String city;
    private String postalCode;
    private String phone;
    private String email;
    private String website;
    private String industry;
    private String currency;
    private Integer employeeCount;
    private String registrationNumber;
    private String vatNumber;
    private boolean isActive;
    private String logoUrl;
    private String slogan;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}