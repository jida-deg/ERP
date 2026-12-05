package com.erp.hrm.employee.service;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentType;
import com.erp.hrm.employee.kafka.events.EmployeeRegisteredEvent;
import com.erp.hrm.employee.kafka.events.EmployeeUpdatedEvent;
import com.erp.hrm.employee.kafka.producer.EmployeeEventProducer;
import com.erp.hrm.employee.mapper.EmployeeMapper;
import com.erp.hrm.employee.repository.EmployeeRepository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class EmployeeKafkaServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeEventProducer employeeEventProducer;
    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        employeeEventProducer = Mockito.mock(EmployeeEventProducer.class);
        employeeService = new EmployeeServiceImpl(
                employeeRepository,
                new EmployeeMapper(),
                employeeEventProducer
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

    private EmployeeRequest employeeRequest() {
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
                null
        );
    }
}
