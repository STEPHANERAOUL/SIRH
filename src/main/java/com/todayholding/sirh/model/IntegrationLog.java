package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "integration_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String integrationType; // ERP, SSO, PAYROLL, etc.

    @Column(nullable = false, length = 50)
    private String provider; // google, microsoft, sap, etc.

    @Column(nullable = false, length = 50)
    private String action; // SYNC, AUTHENTICATE, IMPORT, EXPORT, etc.

    @Column(name = "entity_type", length = 50)
    private String entityType; // EMPLOYEE, CONTRACT, PAYROLL, etc.

    @Column(name = "entity_id")
    private Long entityId;

    @Column(nullable = false, length = 50)
    private String status; // SUCCESS, FAILED, PENDING

    @Column(length = 500)
    private String requestData;

    @Column(length = 1000)
    private String responseData;

    @Column(length = 500)
    private String errorMessage;

    @Column(name = "retry_count")
    private int retryCount = 0;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;
}
