package com.erp.hrm.leave.controller;

import com.erp.hrm.leave.dto.*;
import com.erp.hrm.leave.entity.LeaveStatus;
import com.erp.hrm.leave.service.LeaveService;
import com.erp.hrm.employee.service.AuthenticatedEmployeeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final AuthenticatedEmployeeService authenticatedEmployeeService;

    @PostMapping("/me/requests")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<LeaveRequestResponse> createOwnLeaveRequest(
            @Valid @RequestBody SelfLeaveRequestCreateRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID employeeId = authenticatedEmployeeService.getCurrentEmployeeId(jwt);
        LeaveRequestCreateRequest selfRequest = new LeaveRequestCreateRequest(
                employeeId,
                request.leaveTypeId(),
                request.startDate(),
                request.endDate(),
                request.reason()
        );
        LeaveRequestResponse response =
                leaveService.createLeaveRequest(selfRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me/requests")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<LeaveRequestResponse>> getOwnLeaveRequests(
            @AuthenticationPrincipal Jwt jwt) {

        UUID employeeId = authenticatedEmployeeService.getCurrentEmployeeId(jwt);
        return ResponseEntity.ok(
                leaveService.getEmployeeLeaveRequests(employeeId)
        );
    }

    @PatchMapping("/me/requests/{requestId}/cancel")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<Void> cancelOwnLeaveRequest(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID employeeId = authenticatedEmployeeService.getCurrentEmployeeId(jwt);
        leaveService.cancelEmployeeLeaveRequest(requestId, employeeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/balances")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<LeaveBalanceResponse>> getOwnLeaveBalances(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Integer year) {

        UUID employeeId = authenticatedEmployeeService.getCurrentEmployeeId(jwt);
        int selectedYear = year != null ? year : Year.now().getValue();
        return ResponseEntity.ok(
                leaveService.getEmployeeLeaveBalances(employeeId, selectedYear)
        );
    }

    @GetMapping("/me/types")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<LeaveTypeResponse>> getLeaveTypesForEmployee() {
        return ResponseEntity.ok(leaveService.getAllLeaveTypes());
    }

    // Create a leave request
    @PostMapping("/requests")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<LeaveRequestResponse> createLeaveRequest(
            @Valid @RequestBody LeaveRequestCreateRequest request) {

        LeaveRequestResponse response =
                leaveService.createLeaveRequest(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all leave requests with optional filters
    @GetMapping("/requests")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Page<LeaveRequestResponse>> getAllLeaveRequests(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID leaveTypeId,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            Pageable pageable) {

        LeaveSearchCriteria criteria = new LeaveSearchCriteria(
                employeeId,
                leaveTypeId,
                status,
                startDate,
                endDate
        );

        return ResponseEntity.ok(
                leaveService.getAllLeaveRequests(criteria, pageable)
        );
    }

    // Get a leave request by ID
    @GetMapping("/requests/{id}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<LeaveRequestResponse> getLeaveRequestById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                leaveService.getLeaveRequestById(id)
        );
    }

    // Get leave requests belonging to an employee
    @GetMapping("/employees/{employeeId}/requests")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<LeaveRequestResponse>> getEmployeeLeaveRequests(
            @PathVariable UUID employeeId) {

        return ResponseEntity.ok(
                leaveService.getEmployeeLeaveRequests(employeeId)
        );
    }

    // Approve or reject a leave request
    @PatchMapping("/requests/{requestId}/decision")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<LeaveRequestResponse> approveOrRejectLeaveRequest(
            @PathVariable UUID requestId,
            @Valid @RequestBody LeaveApprovalRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID approverId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                leaveService.approveOrRejectLeaveRequest(
                        requestId,
                        request,
                        approverId
                )
        );
    }

    // Cancel a pending leave request
    @PatchMapping("/requests/{requestId}/cancel")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Void> cancelLeaveRequest(
            @PathVariable UUID requestId) {

        leaveService.cancelLeaveRequest(requestId);

        return ResponseEntity.noContent().build();
    }

    // Get an employee's leave balances
    @GetMapping("/employees/{employeeId}/balances")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<LeaveBalanceResponse>> getEmployeeLeaveBalances(
            @PathVariable UUID employeeId,
            @RequestParam(required = false) Integer year) {

        int selectedYear = year != null ? year : Year.now().getValue();

        return ResponseEntity.ok(
                leaveService.getEmployeeLeaveBalances(
                        employeeId,
                        selectedYear
                )
        );
    }

    // Create a leave type
    @PostMapping("/types")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<LeaveTypeResponse> createLeaveType(
            @Valid @RequestBody LeaveTypeRequest request) {

        LeaveTypeResponse response =
                leaveService.createLeaveType(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all leave types
    @GetMapping("/types")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<LeaveTypeResponse>> getAllLeaveTypes() {

        return ResponseEntity.ok(
                leaveService.getAllLeaveTypes()
        );
    }
}