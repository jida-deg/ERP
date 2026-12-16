package com.erp.hrm.employee.service;

import com.erp.hrm.common.exception.EmployeeNotFoundException;
import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.employee.account.event.EmployeeAccountProvisioningEvent;
import com.erp.hrm.employee.account.service.KeycloakAccountService;
import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmployeeAccountStatus;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.mapper.EmployeeMapper;
import com.erp.hrm.employee.producer.EmployeeEventProducer;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.kafka.event.employee.EmployeeRegisteredEvent;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import com.erp.hrm.kafka.event.employee.EmployeeUpdatedEvent;

import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher eventPublisher;
    private final KeycloakAccountService keycloakAccountService;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper,
            EmployeeEventProducer employeeEventProducer,
            ApplicationEventPublisher eventPublisher,
            KeycloakAccountService keycloakAccountService) {

        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.employeeEventProducer = employeeEventProducer;
        this.eventPublisher = eventPublisher;
        this.keycloakAccountService = keycloakAccountService;
    }

    // Register a new employee
    @Override
    public EmployeeResponse registerEmployee(EmployeeRequest request) {

        if (employeeRepository.existsByEmployeeCode(request.employeeCode())) {
            throw new DuplicateResourceException(
                    "Employee code already exists: " + request.employeeCode()
            );
        }

        if (employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "Email already exists: " + request.email()
            );
        }

        Employee employee = employeeMapper.toEntity(request);
        Employee savedEmployee = employeeRepository.save(employee);

        employeeEventProducer.publishEmployeeRegistered(
                EmployeeRegisteredEvent.from(savedEmployee)
        );

        if (Boolean.TRUE.equals(request.createAccount())) {
            eventPublisher.publishEvent(
                    new EmployeeAccountProvisioningEvent(savedEmployee.getId())
            );
        }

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

    @Override
    public EmployeeResponse updateEmploymentStatus(UUID id, EmploymentStatus status) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        EmploymentStatus previousStatus = employee.getEmploymentStatus();
        if (previousStatus == status) {
            return employeeMapper.toResponse(employee);
        }

        employee.setEmploymentStatus(status);
        Employee updatedEmployee = employeeRepository.save(employee);
        publishEmploymentStatusEvents(updatedEmployee, previousStatus);

        return employeeMapper.toResponse(updatedEmployee);
    }

    @Override
   public void resendEmployeeInvitation(UUID employeeId) {

    Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new EmployeeNotFoundException(
                    "Employee not found with ID: " + employeeId
            ));

    if (employee.getKeycloakUserId() == null) {
        throw new IllegalStateException(
                "This employee does not have a Keycloak account"
        );
    }

    if (employee.getAccountStatus() != EmployeeAccountStatus.INVITATION_PENDING) {
        throw new IllegalStateException(
                "Invitation can only be resent when account status is INVITATION_PENDING"
        );
    }

    keycloakAccountService.sendPasswordSetupInvitation(
            employee.getKeycloakUserId()
    );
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
            publishEmploymentStatusEvents(updatedEmployee, previousStatus);
        }
    }

    private void publishEmploymentStatusEvents(
            Employee employee,
            EmploymentStatus previousStatus) {

        EmployeeStatusChangedEvent event =
                EmployeeStatusChangedEvent.from(employee, previousStatus);

        employeeEventProducer.publishEmployeeStatusChanged(event);

        switch (employee.getEmploymentStatus()) {
            case ACTIVE -> employeeEventProducer.publishEmployeeActivated(event);
            case INACTIVE -> employeeEventProducer.publishEmployeeDeactivated(event);
            case TERMINATED -> employeeEventProducer.publishEmployeeTerminated(event);
            default -> {
            }
        }
    }
}