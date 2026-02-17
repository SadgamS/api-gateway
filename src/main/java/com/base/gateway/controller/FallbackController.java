package com.base.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Fallback Controller
 * <p>
 * Handles circuit breaker fallback responses
 * <p>
 * Clean Code:
 * - Meaningful error messages
 * - Consistent response structure
 * - Proper HTTP status codes
 */
@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {
    @GetMapping("/{service}")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(@PathVariable String service) {
        log.warn("Circuit breaker activated for service: {}", service);

        Map<String, Object> response = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", HttpStatus.SERVICE_UNAVAILABLE.value(),
                "error", "Service Unavailable",
                "message", String.format("The %s service is temporarily unavailable. Please try again later.", service),
                "service", service
        );

        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
    }
}
