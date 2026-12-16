package com.erp.hrm.employee.service;

import static org.mockito.Mockito.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.employee.account.event.EmployeeAccountProvisioningEvent;
import com.erp.hrm.employee.account.service.KeycloakAccountService;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.entity.EmploymentType;
import com.erp.hrm.employee.mapper.EmployeeMapper;
import com.erp.hrm.employee.producer.EmployeeEventProducer;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.kafka.event.employee.EmployeeRegisteredEvent;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import com.erp.hrm.kafka.event.employee.EmployeeUpdatedEvent;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.Mockito;

class EmployeeKafkaServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeEventProducer employeeEventProducer;
    private ApplicationEventPublisher eventPublisher;
    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        employeeEventProducer = Mockito.mock(EmployeeEventProducer.class);
        eventPublisher = Mockito.mock(ApplicationEventPublisher.class);
        employeeService = new EmployeeServiceImpl(
                employeeRepository,
                new EmployeeMapper(),
                employeeEventProducer,
                eventPublisher,
                Mockito.mock(KeycloakAccountService.class)
        );
    }

    @Test
    void publishesRegistrationEventAfterSavingEmployee() {
        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        employeeService.registerEmployee(employeeRequest());

        verify(employeeEventProducer)
                .publishEmployeeRegistered(any(EmployeeRegisteredEvent.class));
    }

    @Test
    void publishesAccountProvisioningEventWhenRequested() {
        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        employeeService.registerEmployee(employeeRequest(true));

        verify(eventPublisher)
                .publishEvent(any(EmployeeAccountProvisioningEvent.class));
    }

    @Test
    void duplicateEmployeeCodeIsReportedAsConflict() {
        when(employeeRepository.existsByEmployeeCode("EMP-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.registerEmployee(employeeRequest())
        );
    }

    @Test
    void duplicateEmailIsReportedAsConflict() {
        when(employeeRepository.existsByEmail("ada@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.registerEmployee(employeeRequest())
        );
    }

    @Test
    void publishesUpdateEventAfterSavingEmployee() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee();
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.updateEmployee(employeeId, employeeRequest());

        verify(employeeEventProducer)
                .publishEmployeeUpdated(any(EmployeeUpdatedEvent.class));
    }

    @Test
    void updatesEmploymentStatusAndPublishesStatusChangedEvent() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee();
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        EmployeeResponse response = employeeService.updateEmploymentStatus(
                employeeId,
                EmploymentStatus.TERMINATED
        );

        assertEquals(EmploymentStatus.TERMINATED, response.employmentStatus());
        verify(employeeRepository).save(employee);
        verify(employeeEventProducer)
                .publishEmployeeStatusChanged(
                        any(EmployeeStatusChangedEvent.class)
                );
    }

    @Test
    void publishesDedicatedEventsForActivationDeactivationAndTermination() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee();
        employee.setEmploymentStatus(EmploymentStatus.INACTIVE);
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.updateEmploymentStatus(employeeId, EmploymentStatus.ACTIVE);
        employeeService.updateEmploymentStatus(employeeId, EmploymentStatus.INACTIVE);
        employeeService.updateEmploymentStatus(employeeId, EmploymentStatus.TERMINATED);

        verify(employeeEventProducer).publishEmployeeActivated(
                any(EmployeeStatusChangedEvent.class)
        );
        verify(employeeEventProducer).publishEmployeeDeactivated(
                any(EmployeeStatusChangedEvent.class)
        );
        verify(employeeEventProducer).publishEmployeeTerminated(
                any(EmployeeStatusChangedEvent.class)
        );
        verify(employeeEventProducer, times(3)).publishEmployeeStatusChanged(
                any(EmployeeStatusChangedEvent.class)
        );
    }

    private EmployeeRequest employeeRequest() {
        return employeeRequest(false);
    }

    private EmployeeRequest employeeRequest(boolean createAccount) {
        return new EmployeeRequest(
                "EMP-001",
                "Ada",
                "Lovelace",
                LocalDate.of(1990, 1, 1),
                "ada@example.com",
                null,
                LocalDate.now(),
                EmploymentType.PERMANENT,
                null,
                null,
                createAccount
        );
    }
}
