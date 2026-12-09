package com.erp.hrm.department.service;

import com.erp.hrm.department.dto.DepartmentRequest;
import com.erp.hrm.department.dto.DepartmentResponse;
import com.erp.hrm.department.dto.DepartmentSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface DepartmentService {

    // Create department
    DepartmentResponse createDepartment(DepartmentRequest request);

    // Get department by ID
    DepartmentResponse getDepartmentById(UUID id);

    // Get all departments with pagination
    Page<DepartmentResponse> getAllDepartments(Pageable pageable);

    // Search and filter departments
    Page<DepartmentResponse> searchDepartments(
            DepartmentSearchCriteria criteria,
            Pageable pageable
    );

    // Update department
    DepartmentResponse updateDepartment(
            UUID id,
            DepartmentRequest request
    );

    // Activate or deactivate department
    DepartmentResponse updateDepartmentStatus(
            UUID id,
            boolean active
    );

    // Delete department
    void deleteDepartment(UUID id);
}