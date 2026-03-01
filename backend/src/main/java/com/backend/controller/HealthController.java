package com.backend.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health(){
        return ResponseEntity.status(HttpStatus.OK).body(
            Map.of(
                "status", "UP",
                "service", "backend",
                "version", "1.0.0",
                "timestamp", Instant.now()
            )
        );
    }
}
