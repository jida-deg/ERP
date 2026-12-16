package com.erp.hrm.employee.account.event;

import com.erp.hrm.employee.account.service.KeycloakAccountService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// import java.util.UUID;

@Component
public class EmployeeAccountProvisioningListener {

    private static final Logger log =
            LoggerFactory.getLogger(EmployeeAccountProvisioningListener.class);

    private final KeycloakAccountService keycloakAccountService;

    public EmployeeAccountProvisioningListener(
            KeycloakAccountService keycloakAccountService) {
        this.keycloakAccountService = keycloakAccountService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void provisionEmployeeAccount(EmployeeAccountProvisioningEvent event) {

        try {
            keycloakAccountService.createEmployeeAccount(event.employeeId());

        } catch (Exception exception) {

            log.error(
                    "Failed to provision Keycloak account for employee {}",
                    event.employeeId(),
                    exception
            );
        }
    }
}