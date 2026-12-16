package com.erp.hrm.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {

    @Test
    void mapsSupportedRolesAndExpandsSystemAdminFromRealmAndClientClaims() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-id")
                .claim("realm_access", Map.of(
                        "roles", List.of(
                                "HR_STAFF",
                                "EMPLOYEE",
                                "SYSTEM_ADMIN",
                                "UNRELATED_ROLE"
                        )
                ))
                .claim("resource_access", Map.of(
                        "hrm-service", Map.of(
                                "roles", List.of("ROLE_HR_ADMIN")
                        ),
                        "other-client", Map.of(
                                "roles", List.of("HR_MANAGER")
                        )
                ))
                .build();

        var authorities = new SecurityConfig()
                .jwtAuthenticationConverter()
                .convert(jwt)
                .getAuthorities();

        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_HR_STAFF")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_HR_ADMIN")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_HR_MANAGER")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_SYSTEM_ADMIN")));
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
        assertFalse(authorities.contains(new SimpleGrantedAuthority("ROLE_UNRELATED_ROLE")));
    }
}
