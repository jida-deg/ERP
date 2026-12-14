package com.erp.hrm.employee.service;

import com.erp.hrm.common.exception.EmployeeNotFoundException;
import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.mapper.EmployeeMapper;
import com.erp.hrm.employee.producer.EmployeeEventProducer;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.kafka.event.employee.EmployeeRegisteredEvent;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import com.erp.hrm.kafka.event.employee.EmployeeUpdatedEvent;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final EmployeeEventProducer employeeEventProducer;

    // Constructor injection
    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper,
            EmployeeEventProducer employeeEventProducer) {

        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.employeeEventProducer = employeeEventProducer;
    }

    // Register a new employee
    @Override
    public EmployeeResponse registerEmployee(EmployeeRequest request) {

        // Business rule 1: Employee code must be unique
        if (employeeRepository.existsByEmployeeCode(request.employeeCode())) {
            throw new DuplicateResourceException(
                    "Employee code already exists: " + request.employeeCode()
            );
        }

        // Business rule 2: Email must be unique
        if (employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "Email already exists: " + request.email()
            );
        }

        // Convert request DTO into Employee entity
        Employee employee = employeeMapper.toEntity(request);

        // Save employee in PostgreSQL
        Employee savedEmployee = employeeRepository.save(employee);

        employeeEventProducer.publishEmployeeRegistered(
                EmployeeRegisteredEvent.from(savedEmployee)
        );

        // Convert saved entity into response DTO
        return employeeMapper.toResponse(savedEmployee);
    }

    // Find employee by UUID
    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(UUID id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        return employeeMapper.toResponse(employee);
    }

    // Retrieve employees with pagination
    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {

        Page<Employee> employees = employeeRepository.findAll(pageable);

        return employees.map(employeeMapper::toResponse);
    }

    // Update an existing employee
    @Override
    public EmployeeResponse updateEmployee(UUID id, EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        // Update employee fields
        employeeMapper.updateEntityFromRequest(request, employee);

        // Save updated employee
        Employee updatedEmployee = employeeRepository.save(employee);

        employeeEventProducer.publishEmployeeUpdated(
                EmployeeUpdatedEvent.from(updatedEmployee)
        );

        return employeeMapper.toResponse(updatedEmployee);
    }

    // Delete an existing employee
    @Override
    public void deleteEmployee(UUID id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        EmploymentStatus previousStatus = employee.getEmploymentStatus();
        employeeMapper.deleteEmployee(employee);
        Employee updatedEmployee = employeeRepository.save(employee);
        if (previousStatus != updatedEmployee.getEmploymentStatus()) {
            employeeEventProducer.publishEmployeeStatusChanged(
                    EmployeeStatusChangedEvent.from(updatedEmployee, previousStatus)
            );
        }
    }
}