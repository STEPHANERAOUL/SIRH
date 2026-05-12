package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.WebSocketSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WebSocketSessionRepository extends JpaRepository<WebSocketSession, Long> {

    Optional<WebSocketSession> findBySessionId(String sessionId);

    @Query("SELECT ws FROM WebSocketSession ws WHERE ws.user.id = :userId AND ws.isActive = true")
    List<WebSocketSession> findActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT ws FROM WebSocketSession ws WHERE ws.user.id = :userId")
    List<WebSocketSession> findByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE WebSocketSession ws SET ws.isActive = false WHERE ws.user.id = :userId")
    void deactivateByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE WebSocketSession ws SET ws.isActive = false WHERE ws.sessionId = :sessionId")
    void deactivateBySessionId(@Param("sessionId") String sessionId);

    @Modifying
    @Query("UPDATE WebSocketSession ws SET ws.isActive = false WHERE ws.lastActivityAt < :inactiveThreshold")
    void deactivateInactiveSessions(@Param("inactiveThreshold") LocalDateTime inactiveThreshold);

    @Query("SELECT ws FROM WebSocketSession ws WHERE ws.isActive = true AND ws.lastActivityAt < :inactiveThreshold")
    List<WebSocketSession> findInactiveSessions(@Param("inactiveThreshold") LocalDateTime inactiveThreshold);

    @Query("SELECT COUNT(ws) FROM WebSocketSession ws WHERE ws.isActive = true")
    long countActiveSessions();

    @Query("SELECT ws.user.id as userId, COUNT(ws) as sessionCount FROM WebSocketSession ws WHERE ws.isActive = true GROUP BY ws.user.id")
    List<Object[]> countActiveSessionsByUser();
}
