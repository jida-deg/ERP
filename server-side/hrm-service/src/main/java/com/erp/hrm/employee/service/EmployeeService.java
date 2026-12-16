package com.erp.hrm.employee.service;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.employee.entity.EmploymentStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EmployeeService {

    void resendEmployeeInvitation(UUID employeeId);

    // Register a new employee
    EmployeeResponse registerEmployee(EmployeeRequest request);

    // Find one employee using their UUID
    EmployeeResponse getEmployeeById(UUID id);
    // Update an existing employee
    EmployeeResponse updateEmployee(UUID id, EmployeeRequest request);

    EmployeeResponse updateEmploymentStatus(UUID id, EmploymentStatus status);

    // Delete an employee
    void deleteEmployee(UUID id);

    // Retrieve employees using pagination
    Page<EmployeeResponse> getAllEmployees(Pageable pageable);
}