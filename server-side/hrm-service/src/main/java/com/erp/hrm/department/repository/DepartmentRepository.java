package com.erp.hrm.department.repository;

import com.erp.hrm.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<Department, UUID>,
        JpaSpecificationExecutor<Department> {

    // Check whether a department code already exists
    boolean existsByDepartmentCode(String departmentCode);

    // Find department by its unique code
    Optional<Department> findByDepartmentCode(String departmentCode);

    // Check whether a department name already exists
    boolean existsByNameIgnoreCase(String name);

    // Check whether another department uses the same code or name
    boolean existsByDepartmentCodeAndIdNot(String departmentCode, UUID id);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    // Check whether a department has child departments
    boolean existsByParentDepartmentId(UUID parentDepartmentId);
}