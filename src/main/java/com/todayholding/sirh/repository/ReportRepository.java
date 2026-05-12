package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    // Trouver les rapports par type
    Page<Report> findByReportType(String reportType, Pageable pageable);

    // Trouver les rapports par créateur
    Page<Report> findByCreatedBy(String createdBy, Pageable pageable);

    // Trouver les rapports par type et créateur
    Page<Report> findByReportTypeAndCreatedBy(String reportType, String createdBy, Pageable pageable);

    // Trouver les rapports par statut
    Page<Report> findByStatus(String status, Pageable pageable);

    // Trouver les rapports par date de création
    List<Report> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les rapports terminés
    List<Report> findByStatusAndCompletedAtIsNotNull(String status);

    // Trouver les rapports en échec
    List<Report> findByStatusAndFailureReasonIsNotNull(String status);

    // Trouver les rapports récents
    @Query("SELECT r FROM Report r ORDER BY r.createdAt DESC")
    List<Report> findRecentReports(Pageable pageable);

    // Compter les rapports par type
    @Query("SELECT r.reportType, COUNT(r) as count FROM Report r GROUP BY r.reportType")
    List<Object[]> countByReportType();

    // Compter les rapports par statut
    @Query("SELECT r.status, COUNT(r) as count FROM Report r GROUP BY r.status")
    List<Object[]> countByStatus();

    // Trouver un rapport par nom
    Optional<Report> findByReportName(String reportName);
}