package com.erp.hrm.employee.account.service;

import java.util.UUID;

public interface KeycloakAccountService {

    /**
     * Create a Keycloak login account for an employee.
     */
    String createEmployeeAccount(UUID employeeId);

    /**
     * Send an invitation email for password setup.
     */
    void sendPasswordSetupInvitation(String keycloakUserId);

    /**
     * Disable an employee's Keycloak account.
     */
    void disableEmployeeAccount(String keycloakUserId);

    /**
     * Enable an employee's Keycloak account.
     */
    void enableEmployeeAccount(String keycloakUserId);
}