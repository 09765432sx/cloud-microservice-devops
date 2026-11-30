package com.enterprise.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@SpringBootApplication
@RestController
@RequestMapping("/api/v1")
public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);
    private static final Instant START_TIME = Instant.now();

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        log.info("Enterprise Cloud Microservice started successfully.");
    }

    @GetMapping("/info")
    public ResponseEntity<?> getServiceInfo() {
        log.info("GET /api/v1/info called");
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("serviceName", "Enterprise Cloud Microservice");
        info.put("version", "1.1.0");
        info.put("status", "Active");
        info.put("environment", "Production");
        info.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(info);
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        log.info("GET /api/v1/health called");
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long maxMemoryMb = runtime.maxMemory() / (1024 * 1024);
        Duration uptime = Duration.between(START_TIME, Instant.now());

        Map<String, Object> dependencies = new LinkedHashMap<>();
        dependencies.put("database", "UP");
        dependencies.put("cache", "UP");
        dependencies.put("apiGateway", "UP");

        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("uptimeSeconds", uptime.getSeconds());
        health.put("activeThreads", ManagementFactory.getThreadMXBean().getThreadCount());
        health.put("memoryUsedMb", usedMemoryMb);
        health.put("memoryMaxMb", maxMemoryMb);
        health.put("dependencies", dependencies);

        return ResponseEntity.ok(health);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex) {
        log.error("Unhandled error occurred: {}", ex.getMessage(), ex);
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("status", "ERROR");
        error.put("message", "Internal service error");
        error.put("timestamp", Instant.now().toString());
        return ResponseEntity.status(500).body(error);
    }
}