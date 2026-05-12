package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.ExternalApiLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExternalApiLogRepository extends JpaRepository<ExternalApiLog, Long> {

    // Trouver les logs par nom d'API
    List<ExternalApiLog> findByApiName(String apiName);

    // Trouver les logs par nom d'API avec pagination
    Page<ExternalApiLog> findByApiName(String apiName, Pageable pageable);

    // Trouver les logs par statut
    List<ExternalApiLog> findByStatus(String status);

    // Trouver les logs par nom d'API et statut
    List<ExternalApiLog> findByApiNameAndStatus(String apiName, String status);

    // Trouver les logs par nom d'API et statut avec pagination
    Page<ExternalApiLog> findByApiNameAndStatus(String apiName, String status, Pageable pageable);

    // Trouver les logs par endpoint
    List<ExternalApiLog> findByEndpoint(String endpoint);

    // Trouver les logs par date de requête
    List<ExternalApiLog> findByRequestTimeBetween(LocalDateTime start, LocalDateTime end);

    // Trouver les logs par durée
    List<ExternalApiLog> findByDurationMsGreaterThan(long durationMs);

    // Compter les logs par nom d'API
    @Query("SELECT e.apiName, COUNT(e) as count FROM ExternalApiLog e GROUP BY e.apiName")
    List<Object[]> countByApiName();

    // Compter les logs par statut
    @Query("SELECT e.status, COUNT(e) as count FROM ExternalApiLog e GROUP BY e.status")
    List<Object[]> countByStatus();

    // Compter les logs par nom d'API et statut
    @Query("SELECT e.apiName, e.status, COUNT(e) as count FROM ExternalApiLog e GROUP BY e.apiName, e.status")
    List<Object[]> countByApiNameAndStatus();

    // Trouver les noms d'API uniques
    @Query("SELECT DISTINCT e.apiName FROM ExternalApiLog e")
    List<String> findAllApiNames();

    // Trouver les logs récents
    @Query("SELECT e FROM ExternalApiLog e ORDER BY e.requestTime DESC")
    List<ExternalApiLog> findRecentLogs(Pageable pageable);

    // Trouver les logs avec une durée supérieure à un seuil
    List<ExternalApiLog> findByDurationMsGreaterThanEqual(long durationMs);

    // Compter les logs par code de statut HTTP
    @Query("SELECT e.responseStatus, COUNT(e) as count FROM ExternalApiLog e WHERE e.responseStatus IS NOT NULL GROUP BY e.responseStatus")
    List<Object[]> countByResponseStatus();

    long deleteByRequestTimeBefore(LocalDateTime threshold);
}