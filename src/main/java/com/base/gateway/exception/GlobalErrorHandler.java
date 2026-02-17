package com.base.gateway.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Global Error Handler
 * <p>
 * Clean Code Principles:
 * - Single Responsibility: Only handles errors
 * - Meaningful names: Clear what it does
 * - DRY: Centralized error handling
 * <p>
 * Clean Architecture:
 * - Infrastructure layer concern
 * - Separated from business logic
 */
@Slf4j
@Component
@Order(-1)
@RequiredArgsConstructor
public class GlobalErrorHandler implements ErrorWebExceptionHandler {
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        log.error("Error occurred: ", ex);

        HttpStatus status = determineHttpStatus(ex);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> errorResponse = buildErrorResponse(ex, status, exchange);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Error writing error response", e);
            return exchange.getResponse().setComplete();
        }
    }

    /**
     * Determine HTTP status from exception
     */
    private HttpStatus determineHttpStatus(Throwable ex) {
        if (ex instanceof ResponseStatusException responseStatusException) {
            return (HttpStatus) responseStatusException.getStatusCode();
        }

        if (ex instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /**
     * Build standardized error response
     */
    private Map<String, Object> buildErrorResponse(
            Throwable ex,
            HttpStatus status,
            ServerWebExchange exchange
    ) {
        return Map.of(
                "timestamp", LocalDateTime.now(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", getErrorMessage(ex),
                "path", exchange.getRequest().getPath().value()
        );
    }

    /**
     * Get user-friendly error message
     */
    private String getErrorMessage(Throwable ex) {
        String message = ex.getMessage();
        return (message != null && !message.isBlank())
                ? message
                : "An unexpected error occurred";
    }

}
