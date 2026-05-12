package com.todayholding.sirh.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payrolls")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private YearMonth month;

    @Column(name = "gross_salary", nullable = false)
    private double grossSalary;

    @Column(name = "base_salary", nullable = false)
    private double baseSalary;

    @Column(name = "allowances", nullable = false)
    private double allowances;

    @Column(name = "bonuses", nullable = false)
    private double bonuses;

    @Column(name = "overtime_pay", nullable = false)
    private double overtimePay;

    @Column(name = "net_salary", nullable = false)
    private double netSalary;

    @Column(nullable = false)
    private double deductions;

    @Column(nullable = false)
    private double taxes;

    @Column(name = "employer_contributions", nullable = false)
    private double employerContributions;

    @Column(name = "employee_contributions", nullable = false)
    private double employeeContributions;

    @Column(name = "generated_at", nullable = false)
    private LocalDate generatedAt;

    @Lob
    @Column(name = "pdf_bulletin")
    private byte[] pdfBulletin;

    @Column(name = "bank_transfer_status", length = 50)
    private String bankTransferStatus; // PENDING, COMPLETED, FAILED

    @Column(name = "bank_transfer_date")
    private LocalDateTime bankTransferDate;

    @Column(name = "bank_transfer_reference", length = 100)
    private String bankTransferReference;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // BANK_TRANSFER, CASH, CHEQUE

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "payroll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PayrollTaxDetail> taxDetails = new ArrayList<>();
    private double totalTaxes;
    private double totalSocialContributions;
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    public Employee getEmployee() { return this.employee; }
    public void setGrossSalary(double grossSalary) { this.grossSalary = grossSalary; }
    public void setTotalTaxes(double totalTaxes) { this.totalTaxes = totalTaxes; }
    public void setTotalSocialContributions(double totalSocialContributions) { this.totalSocialContributions = totalSocialContributions; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    @Column(name = "employee_id", insertable = false, updatable = false)
    private Long employeeId;

    public double getStatus() {
        return  0;
    }
}