package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.IntegrationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IntegrationLogRepository extends JpaRepository<IntegrationLog, Long> {

    List<IntegrationLog> findByIntegrationType(String integrationType);
    List<IntegrationLog> findByProvider(String provider);
    List<IntegrationLog> findByStatus(String status);

    @Query("SELECT il FROM IntegrationLog il WHERE il.integrationType = :integrationType AND il.createdAt BETWEEN :startDate AND :endDate")
    List<IntegrationLog> findByIntegrationTypeAndDateRange(
            @Param("integrationType") String integrationType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT il FROM IntegrationLog il WHERE il.provider = :provider AND il.status = 'FAILED' AND il.createdAt > :since")
    List<IntegrationLog> findFailedByProviderSince(
            @Param("provider") String provider,
            @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(il) FROM IntegrationLog il WHERE il.integrationType = :integrationType AND il.status = 'SUCCESS' AND il.createdAt BETWEEN :startDate AND :endDate")
    long countSuccessByIntegrationTypeAndDateRange(
            @Param("integrationType") String integrationType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT il.integrationType as integrationType, COUNT(il) as count FROM IntegrationLog il WHERE il.createdAt BETWEEN :startDate AND :endDate GROUP BY il.integrationType")
    List<Object[]> countByIntegrationType(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
