package com.todayholding.sirh.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contracts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "contract_number", unique = true, nullable = false, length = 50)
    private String contractNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractType type;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(nullable = false)
    private double baseSalary;

    @Column(name = "allowances")
    private double allowances;

    @Column(name = "deductions")
    private double deductions;

    @Column(name = "net_salary")
    private double netSalary;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;

    @Lob
    @Column(name = "clauses")
    private String clauses;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Column(name = "job_description", length = 1000)
    private String jobDescription;

    @Column(name = "work_location", length = 100)
    private String workLocation;

    @Column(name = "work_schedule", length = 100)
    private String workSchedule;

    @Column(name = "probation_period_months")
    private Integer probationPeriodMonths;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    @Column(name = "signed_by_employee")
    private boolean signedByEmployee = false;

    @Column(name = "signed_by_employer")
    private boolean signedByEmployer = false;

    @Column(name = "employee_signature_date")
    private LocalDate employeeSignatureDate;

    @Column(name = "employer_signature_date")
    private LocalDate employerSignatureDate;

    @Lob
    @Column(name = "employee_signature")
    private byte[] employeeSignature;

    @Lob
    @Column(name = "employer_signature")
    private byte[] employerSignature;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Document> documents = new ArrayList<>();
    private double salary;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    public double getSalary() { return this.salary; }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}