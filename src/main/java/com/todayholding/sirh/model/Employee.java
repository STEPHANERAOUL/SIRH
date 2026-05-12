package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Column(unique = true, nullable = false, length = 50)
    private String matricule;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 20)
    private String gender;

    @Column(length = 20)
    private String maritalStatus;

    @Column(length = 20)
    private String contact;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 50)
    private String country;

    @Column(length = 20)
    private String postalCode;

    @Column(length = 100)
    private String emergencyContactName;

    @Column(length = 20)
    private String emergencyContactPhone;

    @Column(length = 100)
    private String emergencyContactRelationship;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(length = 100)
    private String service;

    @Column(length = 100)
    private String position;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(name = "employment_type", length = 50)
    private String employmentType; // FULL_TIME, PART_TIME, CONTRACTOR, INTERN

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "probation_end_date")
    private LocalDate probationEndDate;

    @Column(length = 50)
    private String status; // ACTIF, INACTIF, EN_CONGE, EN_PROBATION, LICENCIE

    @Column(length = 100)
    private String direction;

    @Column(name = "manager_id")
    private Long managerId;

    @Column(name = "salary")
    private Double salary;

    @Column(name = "salary_currency", length = 3)
    private String salaryCurrency;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "bank_branch", length = 100)
    private String bankBranch;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Column(name = "social_security_number", length = 50)
    private String socialSecurityNumber;

    @Column(name = "education_level", length = 100)
    private String educationLevel;

    @Column(name = "university", length = 100)
    private String university;

    @Column(name = "field_of_study", length = 100)
    private String fieldOfStudy;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "skills", length = 500)
    private String skills;

    @Column(name = "languages", length = 255)
    private String languages;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contract> contracts = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Leave> leaves = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TimeEntry> timeEntries = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payroll> payrolls = new ArrayList<>();

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Document> documents = new ArrayList<>();

    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private BankDetails bankDetails;
    private String countryCode;

    public String getCountryCode() { return this.countryCode; }
    public LocalDate getHireDate() { return this.hireDate; }
    public String getMatricule() { return this.matricule; }

    public void setDob(LocalDate parseDate) {
    }

    public void setEmail(String cellValueAsString) {
    }



    /**********************************************/
    public String getEmail() {
    return this.address;}

    private  String dob;
    public String getDob() {
        return this.dob;
    }
}