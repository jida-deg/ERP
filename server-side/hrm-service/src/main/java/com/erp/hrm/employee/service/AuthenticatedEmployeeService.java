package com.erp.hrm.employee.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmployeeAccountStatus;
import com.erp.hrm.employee.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticatedEmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional
    public UUID getCurrentEmployeeId(Jwt jwt) {

        // 1. Get the Keycloak user ID from the JWT subject.
        String keycloakUserId = jwt.getSubject();

        if (keycloakUserId == null || keycloakUserId.isBlank()) {
            throw new AccessDeniedException(
                    "Authenticated account does not have a valid identity."
            );
        }

        // 2. Find the employee linked to this Keycloak account.
        Employee employee = employeeRepository
                .findByKeycloakUserId(keycloakUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employee profile is linked to this account."
                ));

        // 3. Mark the account active after successful authentication.
        if (employee.getAccountStatus()
                == EmployeeAccountStatus.INVITATION_PENDING) {

            employee.setAccountStatus(EmployeeAccountStatus.ACTIVE);

            employeeRepository.save(employee);
        }

        // 4. Return the employee ID.
        return employee.getId();
    }
}