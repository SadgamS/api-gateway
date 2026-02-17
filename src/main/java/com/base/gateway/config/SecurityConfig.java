package com.base.gateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security Configuration
 * <p>
 * Clean Code Principles Applied:
 * - Single Responsibility: Only handles security configuration
 * - Readable: Clear method and variable names
 * - DRY: Constants for repeated values
 * - Open/Closed: Can be extended without modification
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // Constants - Clean Code: Magic numbers/strings as named constants
    private static final String[] PUBLIC_ROUTES = {
            "/api/v1/auth/**",
            "/api/v1/products/**",
            "/api/v1/reviews/**",
            "/actuator/**",
            "/fallback/**"
    };

    private static final String[] ADMIN_ROUTES = {
            "/api/v1/admin/**",
            "/api/v1/inventory/**"
    };

    private static final List<String> ALLOWED_ORIGINS = Arrays.asList(
            "http://localhost:3000",
            "http://localhost:5173",
            "https://yourdomain.com"
    );

    /**
     * Configure security filter chain
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(PUBLIC_ROUTES).permitAll()
                        .pathMatchers(ADMIN_ROUTES).hasRole("ADMIN")
                        .anyExchange().authenticated()
                )
                .build();
    }

    /**
     * Configure CORS
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = createCorsConfiguration();
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Create CORS configuration
     */
    private CorsConfiguration createCorsConfiguration() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(ALLOWED_ORIGINS);
        configuration.setAllowedMethods(getAllowedMethods());
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(getExposedHeaders());
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        return configuration;
    }

    /**
     * Get allowed HTTP methods
     */
    private List<String> getAllowedMethods() {
        return Arrays.asList(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.OPTIONS.name()
        );
    }

    /**
     * Get exposed headers for client access
     */
    private List<String> getExposedHeaders() {
        return Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Total-Count"
        );
    }

}
