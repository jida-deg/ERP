package com.erp.hrm.employee.controller;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.service.AuthenticatedEmployeeService;
import com.erp.hrm.employee.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final AuthenticatedEmployeeService authenticatedEmployeeService;

    public EmployeeController(
            EmployeeService employeeService,
            AuthenticatedEmployeeService authenticatedEmployeeService) {
        this.employeeService = employeeService;
        this.authenticatedEmployeeService = authenticatedEmployeeService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<EmployeeResponse> getCurrentEmployee(
            @AuthenticationPrincipal Jwt jwt) {

        UUID employeeId = authenticatedEmployeeService.getCurrentEmployeeId(jwt);
        return ResponseEntity.ok(employeeService.getEmployeeById(employeeId));
    }

    // Register a new employee
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER')")
    @PostMapping
    public ResponseEntity<EmployeeResponse> registerEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse response =
                employeeService.registerEmployee(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
    
  
    // Retrieve employee by ID
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER', 'HR_STAFF')")
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable UUID id) {

        EmployeeResponse response =
                employeeService.getEmployeeById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<EmployeeResponse> updateEmploymentStatus(
            @PathVariable UUID id,
            @RequestParam EmploymentStatus status) {

        return ResponseEntity.ok(
                employeeService.updateEmploymentStatus(id, status)
        );
    }

    // Retrieve all employees with pagination
    @PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER', 'HR_STAFF')")
    @GetMapping
    public ResponseEntity<Page<EmployeeResponse>> getAllEmployees(
            @PageableDefault(
                    size = 20,
                    sort = "hireDate",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        Page<EmployeeResponse> employees =
                employeeService.getAllEmployees(pageable);

        return ResponseEntity.ok(employees);
    }

    @PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable UUID id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/resend-invitation")
@PreAuthorize("hasAnyRole('HR_ADMIN', 'HR_MANAGER')")
public ResponseEntity<Void> resendEmployeeInvitation(
        @PathVariable UUID id) {

    employeeService.resendEmployeeInvitation(id);

    return ResponseEntity.noContent().build();
}
}