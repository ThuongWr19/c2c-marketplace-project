package com.marketplace.health;

import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Platform health endpoints.
 *
 * E-001: GET /health E-002: GET /api/v1/health E-003: GET /api/v1/health/db
 * E-004: GET /api/v1/health/redis
 */
@RestController
public class HealthController {
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    /**
     * E-001: Simple liveness check.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", "ok");

        return ResponseEntity.ok(body);
    }

    /**
     * E-002: Aggregate health check for DB and Redis.
     */
    @GetMapping("/api/v1/health")
    public ResponseEntity<Map<String, Object>> aggregateHealth() {
        boolean dbUp = healthService.isDatabaseUp();
        boolean redisUp = healthService.isRedisUp();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", dbUp && redisUp ? "UP" : "DEGRADED");
        body.put("db", dbUp ? "UP" : "DOWN");
        body.put("redis", redisUp ? "UP" : "DOWN");

        if (dbUp && redisUp)
            return ResponseEntity.ok(body);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    /**
     * E-003: Database health check.
     */
    @GetMapping("/api/v1/health/db")
    public ResponseEntity<Map<String, String>> databaseHealth() {
        boolean dbUp = healthService.isDatabaseUp();

        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", dbUp ? "UP" : "DOWN");

        if (dbUp) {
            return ResponseEntity.ok(body);
        }

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    /**
     * E-004: Redis health check.
     */
    @GetMapping("/api/v1/health/redis")
    public ResponseEntity<Map<String, String>> redisHealth() {
        boolean redisUp = healthService.isRedisUp();

        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", redisUp ? "UP" : "DOWN");

        if (redisUp) {
            return ResponseEntity.ok(body);
        }

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
