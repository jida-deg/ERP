package com.erp.hrm.employee.account.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "keycloak")
public record KeycloakProperties(
        String serverUrl,
        String realm,
        Admin admin
) {
    public record Admin(
            String clientId,
            String clientSecret,
            String roleClientId
    ) {}
}