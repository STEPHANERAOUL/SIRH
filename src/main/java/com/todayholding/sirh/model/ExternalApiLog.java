package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "external_api_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalApiLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_name", nullable = false, length = 50)
    private String apiName; // Ex: "ERP", "BANK", "SSO"

    @Column(name = "endpoint", nullable = false, length = 255)
    private String endpoint; // Ex: "/api/employees"

    @Column(name = "method", nullable = false, length = 10)
    private String method; // GET, POST, PUT, DELETE, PATCH

    @Column(name = "request_data", columnDefinition = "TEXT")
    private String requestData; // Corps de la requête

    @Column(name = "response_data", columnDefinition = "TEXT")
    private String responseData; // Corps de la réponse

    @Column(name = "status", nullable = false, length = 20)
    private String status; // PENDING, SUCCESS, FAILED, ERROR

    @Column(name = "response_status")
    private Integer responseStatus; // Code HTTP de la réponse

    @Column(name = "request_time", nullable = false)
    @CreationTimestamp
    private LocalDateTime requestTime;

    @Column(name = "response_time")
    private LocalDateTime responseTime;

    @Column(name = "duration_ms")
    private Long durationMs; // Durée de la requête en millisecondes

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "created_by", length = 50)
    private String createdBy;
}