package com.base.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

/**
 * Global Logging Filter
 * <p>
 * Clean Code Principles:
 * - Single Responsibility: Only logs requests/responses
 * - Small Methods: Each method has one clear purpose
 * - Meaningful Names: Self-documenting
 * - Constants: No magic strings
 * <p>
 * Clean Architecture:
 * - Infrastructure concern (logging) separated from business logic
 */
@Slf4j
@Component
public class LogginFilter implements GlobalFilter, Ordered {
    private static final String START_TIME_ATTRIBUTE = "startTime";
    private static final String REQUEST_ID_ATTRIBUTE = "requestId";
    private static final long SLOW_REQUEST_THRESHOLD_MS = 1000;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        recordStartTime(exchange);
        String requestId = generateAndStoreRequestId(exchange);

        logIncomingRequest(exchange.getRequest(), requestId);

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> logOutgoingResponse(exchange, requestId)));
    }

    /**
     * Record request start time
     */
    private void recordStartTime(ServerWebExchange exchange) {
        exchange.getAttributes().put(START_TIME_ATTRIBUTE, Instant.now());
    }

    /**
     * Generate and store request ID
     */
    private String generateAndStoreRequestId(ServerWebExchange exchange) {
        String requestId = java.util.UUID.randomUUID().toString();
        exchange.getAttributes().put(REQUEST_ID_ATTRIBUTE, requestId);
        return requestId;
    }

    /**
     * Log incoming request
     */
    private void logIncomingRequest(ServerHttpRequest request, String requestId) {
        log.info(">>> Request ID: {} | {} {} from {}",
                requestId,
                request.getMethod(),
                request.getURI(),
                request.getRemoteAddress()
        );
    }

    /**
     * Log outgoing response
     */
    private void logOutgoingResponse(ServerWebExchange exchange, String requestId) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        Instant startTime = (Instant) exchange.getAttribute(START_TIME_ATTRIBUTE);
        Duration duration = calculateDuration(startTime);

        log.info("<<< Request ID: {} | {} {} | Status: {} | Duration: {} ms",
                requestId,
                request.getMethod(),
                request.getURI(),
                response.getStatusCode(),
                duration.toMillis()
        );

        logSlowRequestIfNeeded(request, duration);
    }

    /**
     * Calculate request duration
     */
    private Duration calculateDuration(Instant startTime) {
        if (startTime == null) {
            return Duration.ZERO;
        }
        return Duration.between(startTime, Instant.now());
    }

    /**
     * Log warning for slow requests
     */
    private void logSlowRequestIfNeeded(ServerHttpRequest request, Duration duration) {
        if (duration.toMillis() <= SLOW_REQUEST_THRESHOLD_MS) {
            return;
        }

        log.warn("⚠️ Slow request detected: {} {} took {} ms",
                request.getMethod(),
                request.getURI(),
                duration.toMillis()
        );
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
