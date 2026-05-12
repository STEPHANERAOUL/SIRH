package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Notification;
import com.todayholding.sirh.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des notifications.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = false")
    long countUnreadByUserId(@Param("userId") Long userId);

    @Query("SELECT n FROM Notification n WHERE n.type = :type AND n.user.id = :userId")
    List<Notification> findByTypeAndUserId(@Param("type") NotificationType type, @Param("userId") Long userId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId")
    void markAllAsReadByUserId(@Param("userId") Long userId);

    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate")
    List<Notification> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.createdAt > :lastReadTime")
    List<Notification> findNewSince(@Param("userId") Long userId, @Param("lastReadTime") LocalDateTime lastReadTime);

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = false AND n.createdAt > :lastReadTime")
    List<Notification> findNewUnreadSince(@Param("userId") Long userId, @Param("lastReadTime") LocalDateTime lastReadTime);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Query(nativeQuery = true,
            value = "SELECT * FROM notifications n WHERE n.user_id = :userId AND " +
                    "(n.message LIKE %:query% OR n.metadata LIKE %:query%) ORDER BY n.created_at DESC")
    List<Notification> searchNotifications(@Param("userId") Long userId, @Param("query") String query);

    long deleteByIsReadTrueAndReadAtBefore(LocalDateTime threshold);

    List<Notification> findByUserIdAndIsReadFalse(Long userId);
}