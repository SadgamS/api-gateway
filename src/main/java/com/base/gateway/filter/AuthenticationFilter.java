package com.base.gateway.filter;

import com.base.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Authentication Filter
 * <p>
 * Clean Architecture Principles:
 * - Infrastructure Layer: Handles HTTP concerns
 * - Single Responsibility: Only validates JWT tokens
 * - Dependency Inversion: Depends on JwtUtil abstraction
 * <p>
 * Clean Code Principles:
 * - Small Functions: Each method has one clear purpose
 * - Meaningful Names: Self-documenting code
 * - Error Handling: Proper exception handling
 * - DRY: No code duplication
 */
@Slf4j
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    private final JwtUtil jwtUtil;

    public AuthenticationFilter(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            if (!hasAuthorizationHeader(request)) {
                return onError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = getAuthorizationHeader(request);
            String token = jwtUtil.extractTokenFromHeader(authHeader);

            if (token == null) {
                return onError(exchange, "Invalid authorization header format", HttpStatus.UNAUTHORIZED);
            }

            return validateAndProcessToken(exchange, chain, token);
        };
    }

    /**
     * Validate token and process request
     */
    private Mono<Void> validateAndProcessToken(
            ServerWebExchange exchange,
            org.springframework.cloud.gateway.filter.GatewayFilterChain chain,
            String token
    ) {
        try {
            if (!jwtUtil.validateToken(token)) {
                return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
            }

            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);

            ServerHttpRequest modifiedRequest = buildModifiedRequest(exchange, username, role);

            logSuccessfulAuthentication(username, role);

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            log.error("Authentication error: {}", e.getMessage(), e);
            return onError(exchange, "Authentication failed", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * Build request with user context headers
     */
    private ServerHttpRequest buildModifiedRequest(
            ServerWebExchange exchange,
            String username,
            String role
    ) {
        return exchange.getRequest()
                .mutate()
                .header(USER_ID_HEADER, username)
                .header(USER_ROLE_HEADER, role)
                .header(REQUEST_ID_HEADER, generateRequestId())
                .build();
    }

    /**
     * Check if request has authorization header
     */
    private boolean hasAuthorizationHeader(ServerHttpRequest request) {
        return request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION);
    }

    /**
     * Get authorization header value
     */
    private String getAuthorizationHeader(ServerHttpRequest request) {
        return request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    }

    /**
     * Generate unique request ID for tracing
     */
    private String generateRequestId() {
        return java.util.UUID.randomUUID().toString();
    }

    /**
     * Log successful authentication
     */
    private void logSuccessfulAuthentication(String username, String role) {
        log.debug("User {} authenticated successfully with role {}", username, role);
    }

    /**
     * Handle authentication errors
     */
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        log.warn("Authentication failed: {}", message);
        return response.setComplete();
    }

    /**
     * Configuration class
     */
    public static class Config {
        // Future configuration properties can be added here
    }
}
