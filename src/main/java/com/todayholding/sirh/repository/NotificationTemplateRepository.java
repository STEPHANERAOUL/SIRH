package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des templates de notification.
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    Optional<NotificationTemplate> findByName(String name);

    Optional<NotificationTemplate> findByEventTypeAndChannelAndIsActiveTrue(String eventType, String channel);

    List<NotificationTemplate> findByEventTypeAndIsActiveTrue(String eventType);

    List<NotificationTemplate> findByChannelAndIsActiveTrue(String channel);

    List<NotificationTemplate> findByIsActiveTrue();

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.name LIKE %:query% OR nt.eventType LIKE %:query%")
    List<NotificationTemplate> searchNotificationTemplates(@Param("query") String query);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.eventType = :eventType AND nt.isActive = true ORDER BY nt.channel")
    List<NotificationTemplate> findActiveByEventTypeOrderByChannel(@Param("eventType") String eventType);
}