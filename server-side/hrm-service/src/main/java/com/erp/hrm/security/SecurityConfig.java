package com.erp.hrm.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);
    private static final Set<String> APPLICATION_ROLES =
            Set.of(
                    "SYSTEM_ADMIN",
                    "HR_STAFF",
                    "HR_MANAGER",
                    "HR_ADMIN",
                    "EMPLOYEE"
            );

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    // Configure HTTP security
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .cors(Customizer.withDefaults())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Public welcome and health endpoints
                        .requestMatchers("/", "/actuator/health", "/actuator/health/**").permitAll()

                        // Employee self-service endpoints resolve the employee from the token.
                        .requestMatchers(
                                "/api/v1/employees/me",
                                "/api/v1/attendance/me",
                                "/api/v1/attendance/me/**",
                                "/api/v1/leaves/me/**"
                        )
                        .hasRole("EMPLOYEE")

                        // Employee read access
                        .requestMatchers(HttpMethod.GET, "/api/v1/employees/**")
                        .hasAnyRole("HR_STAFF", "HR_MANAGER", "HR_ADMIN")

                        // Employee registration
                        .requestMatchers(HttpMethod.POST, "/api/v1/employees/**")
                        .hasAnyRole("HR_MANAGER", "HR_ADMIN")

                        // Employee modification
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/employees/**"
                        )
                        .hasAnyRole("HR_MANAGER", "HR_ADMIN")

                        // Employee deletion
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/employees/**"
                        )
                        .hasRole("HR_ADMIN")

                        // HR operations are restricted to HR roles.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/departments/**",
                                "/api/v1/positions/**",
                                "/api/v1/recruitment/**"
                        )
                        .hasAnyRole("HR_STAFF", "HR_MANAGER", "HR_ADMIN")
                        .requestMatchers(
                                "/api/v1/departments/**",
                                "/api/v1/positions/**",
                                "/api/v1/recruitment/**"
                        )
                        .hasAnyRole("HR_MANAGER", "HR_ADMIN")
                        .requestMatchers("/api/v1/**")
                        .hasAnyRole("HR_STAFF", "HR_MANAGER", "HR_ADMIN")

                        // All non-API requests still require authentication.
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }

    // Read application roles from Keycloak and preserve scope authorities.
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopeAuthoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        Converter<Jwt, Collection<GrantedAuthority>> authoritiesConverter = jwt -> {
            Collection<GrantedAuthority> authorities =
                    new ArrayList<>(scopeAuthoritiesConverter.convert(jwt));

            Object realmRoles = jwt.getClaimAsMap("realm_access");
            addApplicationRoles(realmRoles, authorities);

            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            Object clientAccess = resourceAccess == null
                    ? null
                    : resourceAccess.get("hrm-service");
            addApplicationRoles(clientAccess, authorities);

            logger.debug("Spring authorities: {}", authorities);
            return authorities;
        };

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }

    private static void addApplicationRoles(
            Object accessClaims,
            Collection<GrantedAuthority> authorities) {

        if (!(accessClaims instanceof Map<?, ?> claims) ||
                !(claims.get("roles") instanceof Collection<?> roles)) {
            return;
        }

        for (Object role : roles) {
            if (role instanceof String roleName) {
                String normalizedRole = roleName.startsWith("ROLE_")
                        ? roleName.substring("ROLE_".length())
                        : roleName;

                if (APPLICATION_ROLES.contains(normalizedRole)) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + normalizedRole));
                    if ("SYSTEM_ADMIN".equals(normalizedRole)) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_HR_ADMIN"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_HR_MANAGER"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_HR_STAFF"));
                    }
                }
            }
        }
    }

    // Configure frontend access
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        List<String> origins = new ArrayList<>();
        for (String origin : allowedOrigins.split(",")) {
            String trimmedOrigin = origin.trim();
            if (!trimmedOrigin.isBlank()) {
                origins.add(trimmedOrigin);
            }
        }
        configuration.setAllowedOrigins(origins);

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}