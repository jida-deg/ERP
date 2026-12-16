package com.erp.hrm.employee.repository;

import com.erp.hrm.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByKeycloakUserId(String keycloakUserId);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);
    // Optional<Employee> findByKeycloakUserId(String keycloakUserId);
}