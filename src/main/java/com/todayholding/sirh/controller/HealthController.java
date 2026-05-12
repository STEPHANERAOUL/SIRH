package com.todayholding.sirh.controller;

import com.todayholding.sirh.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Santé", description = "Endpoints pour le monitoring de la santé de l'application")
public class HealthController {

    @Autowired
    private HealthEndpoint healthEndpoint;

    @Autowired
    private InfoEndpoint infoEndpoint;

    @Operation(summary = "Vérifier la santé de l'application", description = "Retourne l'état de santé global de l'application")
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkHealth() {
        try {
            Map<String, Object> health = healthEndpoint.health().getComponents();
            return ResponseEntity.ok(ApiResponse.success("État de santé de l'application", health));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la santé: " + e.getMessage(), "HEALTH_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Récupérer les informations de l'application", description = "Retourne les informations de base sur l'application (version, nom, etc.)")
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getApplicationInfo() {
        try {
            Map<String, Object> info = infoEndpoint.info();
            return ResponseEntity.ok(ApiResponse.success("Informations de l'application", info));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la récupération des informations: " + e.getMessage(), "INFO_RETRIEVAL_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la connectivité à la base de données", description = "Vérifie si la base de données est accessible")
    @GetMapping("/db")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkDatabaseHealth() {
        try {
            Map<String, Object> dbHealth = healthEndpoint.healthForPath("db").getComponents();
            return ResponseEntity.ok(ApiResponse.success("État de la base de données", dbHealth));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de la base de données: " + e.getMessage(), "DB_HEALTH_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier la connectivité à Redis", description = "Vérifie si Redis est accessible")
    @GetMapping("/redis")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkRedisHealth() {
        try {
            Map<String, Object> redisHealth = healthEndpoint.healthForPath("redis").getComponents();
            return ResponseEntity.ok(ApiResponse.success("État de Redis", redisHealth));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de Redis: " + e.getMessage(), "REDIS_HEALTH_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Vérifier l'espace disque", description = "Vérifie l'espace disque disponible")
    @GetMapping("/disk")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkDiskSpace() {
        try {
            Map<String, Object> diskHealth = healthEndpoint.healthForPath("diskSpace").getComponents();
            return ResponseEntity.ok(ApiResponse.success("État de l'espace disque", diskHealth));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erreur lors de la vérification de l'espace disque: " + e.getMessage(), "DISK_SPACE_CHECK_FAILED")
            );
        }
    }

    @Operation(summary = "Ping simple", description = "Endpoint simple pour vérifier que l'application répond")
    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<String>> ping() {
        return ResponseEntity.ok(ApiResponse.success("Pong", "Pong"));
    }
}