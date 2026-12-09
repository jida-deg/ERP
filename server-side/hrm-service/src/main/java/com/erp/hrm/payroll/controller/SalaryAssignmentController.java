package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.dto.SalaryAssignmentRequest;
import com.erp.hrm.payroll.dto.SalaryAssignmentResponse;
import com.erp.hrm.payroll.service.SalaryAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/assignments")
@RequiredArgsConstructor
public class SalaryAssignmentController {

    private final SalaryAssignmentService salaryAssignmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public SalaryAssignmentResponse createAssignment(
            @Valid @RequestBody SalaryAssignmentRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID assignedBy = UUID.fromString(jwt.getSubject());

        return salaryAssignmentService.createAssignment(
                request,
                assignedBy
        );
    }

    @GetMapping("/{assignmentId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public SalaryAssignmentResponse getAssignmentById(
            @PathVariable UUID assignmentId
    ) {
        return salaryAssignmentService.getAssignmentById(assignmentId);
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public List<SalaryAssignmentResponse> getEmployeeAssignments(
            @PathVariable UUID employeeId
    ) {
        return salaryAssignmentService.getEmployeeAssignments(employeeId);
    }

    @GetMapping("/employee/{employeeId}/effective")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public SalaryAssignmentResponse getEffectiveAssignment(
            @PathVariable UUID employeeId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return salaryAssignmentService.getEffectiveAssignment(
                employeeId,
                date
        );
    }

    @PatchMapping("/{assignmentId}/deactivate")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public SalaryAssignmentResponse deactivateAssignment(
            @PathVariable UUID assignmentId
    ) {
        return salaryAssignmentService.deactivateAssignment(assignmentId);
    }
}