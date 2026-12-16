package com.erp.hrm.employee.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.common.exception.EmployeeNotFoundException;
import com.erp.hrm.employee.account.service.KeycloakAccountService;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import com.erp.hrm.employee.mapper.EmployeeMapper;
import com.erp.hrm.employee.producer.EmployeeEventProducer;
import com.erp.hrm.employee.repository.EmployeeRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.Mockito;

class EmployeeDeleteServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeServiceImpl employeeService;
    private EmployeeEventProducer employeeEventProducer;

    @BeforeEach
    void setUp() {
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        employeeEventProducer = Mockito.mock(EmployeeEventProducer.class);
        employeeService = new EmployeeServiceImpl(
                employeeRepository,
                new EmployeeMapper(),
                employeeEventProducer,
                Mockito.mock(ApplicationEventPublisher.class),
                Mockito.mock(KeycloakAccountService.class)
        );
    }

    @Test
    void marksExistingEmployeeInactive() {
        UUID id = UUID.randomUUID();
        Employee employee = new Employee();
        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.deleteEmployee(id);

        assertEquals(EmploymentStatus.INACTIVE, employee.getEmploymentStatus());
        verify(employeeRepository).save(employee);
        verify(employeeEventProducer).publishEmployeeStatusChanged(
                Mockito.any(EmployeeStatusChangedEvent.class)
        );
    }

    @Test
    void reportsMissingEmployeeAndDoesNotDelete() {
        UUID id = UUID.randomUUID();
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployee(id)
        );

        verify(employeeRepository, Mockito.never()).delete(Mockito.any(Employee.class));
    }
}
