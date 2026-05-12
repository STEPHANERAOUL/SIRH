package com.todayholding.sirh.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_name", nullable = false, length = 100)
    private String reportName;

    @Column(name = "report_type", nullable = false, length = 50)
    private String reportType; // Ex: EMPLOYEE_LIST, LEAVE_REPORT, PAYROLL_SUMMARY

    @Column(name = "format", nullable = false, length = 10)
    private String format; // PDF, EXCEL, CSV

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters; // Paramètres du rapport en JSON

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING"; // PENDING, GENERATING, COMPLETED, FAILED

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    // Méthodes utilitaires pour les paramètres
    @Transient
    private Map<String, Object> parametersMap;

    public Map<String, Object> getParametersMap() {
        if (parametersMap == null && parameters != null) {
            try {
                // Utiliser Jackson ou Gson pour désérialiser le JSON
                // Exemple avec Jackson: new ObjectMapper().readValue(parameters, Map.class);
                // Pour simplifier, on retourne une map vide
                parametersMap = Map.of();
            } catch (Exception e) {
                parametersMap = Map.of();
            }
        }
        return parametersMap;
    }

    public void setParametersMap(Map<String, Object> parametersMap) {
        this.parametersMap = parametersMap;
        // Sérialiser en JSON pour le stockage
        // Exemple avec Jackson: this.parameters = new ObjectMapper().writeValueAsString(parametersMap);
    }
}