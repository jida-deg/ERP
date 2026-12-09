package com.erp.hrm.employee.repository;

import com.erp.hrm.employee.entity.Employee;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    // Find an employee using their employee code
    Optional<Employee> findByEmployeeCode(String employeeCode);

    // Find an employee using their email
    Optional<Employee> findByEmail(String email);

    // Check whether an employee code already exists
    boolean existsByEmployeeCode(String employeeCode);

    // Check whether an email already exists
    boolean existsByEmail(String email);
}