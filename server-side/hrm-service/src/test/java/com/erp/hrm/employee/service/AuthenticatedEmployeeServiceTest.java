package com.erp.hrm.employee.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

class AuthenticatedEmployeeServiceTest {

    private EmployeeRepository employeeRepository;
    private AuthenticatedEmployeeService authenticatedEmployeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        authenticatedEmployeeService =
                new AuthenticatedEmployeeService(employeeRepository);
    }

    @Test
    void resolvesTheEmployeeUsingTheAuthenticatedEmail() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = mock(Employee.class);
        when(employee.getId()).thenReturn(employeeId);
        when(employeeRepository.findByEmail("employee@example.com"))
                .thenReturn(Optional.of(employee));

        assertEquals(
                employeeId,
                authenticatedEmployeeService.getCurrentEmployeeId(jwtWithEmail())
        );
        verify(employeeRepository).findByEmail("employee@example.com");
    }

    @Test
    void rejectsAccountsWithoutAnEmailClaim() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-id")
                .build();

        assertThrows(
                AccessDeniedException.class,
                () -> authenticatedEmployeeService.getCurrentEmployeeId(jwt)
        );
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void rejectsAccountsWithoutAnEmployeeProfile() {
        when(employeeRepository.findByEmail("employee@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> authenticatedEmployeeService.getCurrentEmployeeId(jwtWithEmail())
        );
    }

    private Jwt jwtWithEmail() {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-id")
                .claim("email", "employee@example.com")
                .build();
    }
}
