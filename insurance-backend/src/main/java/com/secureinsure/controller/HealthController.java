package com.secureinsure.controller;

import com.secureinsure.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
public class HealthController {

    private final Instant startTime = Instant.now();

    @GetMapping("/api/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        return ResponseEntity.ok(ApiResponse.success("OK", Map.of(
                "status", "UP",
                "timestamp", Instant.now().toString(),
                "uptime", java.time.Duration.between(startTime, Instant.now()).toSeconds() + "s"
        )));
    }
}
