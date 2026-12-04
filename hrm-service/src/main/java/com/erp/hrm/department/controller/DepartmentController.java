package com.erp.hrm.department.controller;

import com.erp.hrm.department.dto.DepartmentRequest;
import com.erp.hrm.department.dto.DepartmentResponse;
import com.erp.hrm.department.dto.DepartmentSearchCriteria;
import com.erp.hrm.department.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    // Create department
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {

        DepartmentResponse response =
                departmentService.createDepartment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all departments
    @GetMapping
    public ResponseEntity<Page<DepartmentResponse>> getAllDepartments(
            @PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(
                departmentService.getAllDepartments(pageable)
        );
    }

    // Get department by ID
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                departmentService.getDepartmentById(id)
        );
    }

    // Search departments
    @GetMapping("/search")
    public ResponseEntity<Page<DepartmentResponse>> searchDepartments(
            @ModelAttribute DepartmentSearchCriteria criteria,
            @PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(
                departmentService.searchDepartments(criteria, pageable)
        );
    }

    // Update department
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable UUID id,
            @Valid @RequestBody DepartmentRequest request) {

        return ResponseEntity.ok(
                departmentService.updateDepartment(id, request)
        );
    }

    // Activate or deactivate department
    @PatchMapping("/{id}/status")
    public ResponseEntity<DepartmentResponse> updateDepartmentStatus(
            @PathVariable UUID id,
            @RequestParam boolean active) {

        return ResponseEntity.ok(
                departmentService.updateDepartmentStatus(id, active)
        );
    }

    // Delete department
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(
            @PathVariable UUID id) {

        departmentService.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}