package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.dto.*;
import com.erp.hrm.payroll.service.PayrollService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    // SALARY STRUCTURES

    @PostMapping("/structures")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<SalaryStructureResponse> createSalaryStructure(
            @Valid @RequestBody SalaryStructureRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payrollService.createSalaryStructure(request));
    }

    @PutMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<SalaryStructureResponse> updateSalaryStructure(
            @PathVariable UUID id,
            @Valid @RequestBody SalaryStructureRequest request
    ) {
        return ResponseEntity.ok(
                payrollService.updateSalaryStructure(id, request)
        );
    }

    @GetMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<SalaryStructureResponse> getSalaryStructure(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                payrollService.getSalaryStructureById(id)
        );
    }

    @GetMapping("/structures")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<SalaryStructureResponse>> getAllSalaryStructures() {
        return ResponseEntity.ok(
                payrollService.getAllSalaryStructures()
        );
    }

    // SALARY COMPONENTS

    @PostMapping("/components")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<SalaryComponentResponse> createSalaryComponent(
            @Valid @RequestBody SalaryComponentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payrollService.createSalaryComponent(request));
    }

    @PutMapping("/components/{id}")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<SalaryComponentResponse> updateSalaryComponent(
            @PathVariable UUID id,
            @Valid @RequestBody SalaryComponentRequest request
    ) {
        return ResponseEntity.ok(
                payrollService.updateSalaryComponent(id, request)
        );
    }

    @GetMapping("/structures/{structureId}/components")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<SalaryComponentResponse>> getSalaryComponents(
            @PathVariable UUID structureId
    ) {
        return ResponseEntity.ok(
                payrollService.getSalaryComponents(structureId)
        );
    }

    // PAYROLL PERIODS

    @PostMapping("/periods")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<PayrollPeriodResponse> createPayrollPeriod(
            @Valid @RequestBody PayrollPeriodRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payrollService.createPayrollPeriod(request));
    }

    @GetMapping("/periods/{id}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<PayrollPeriodResponse> getPayrollPeriod(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                payrollService.getPayrollPeriodById(id)
        );
    }

    @GetMapping("/periods")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<PayrollPeriodResponse>> getAllPayrollPeriods() {
        return ResponseEntity.ok(
                payrollService.getAllPayrollPeriods()
        );
    }

    // PAYROLL RECORDS

    @GetMapping("/records/list")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<PayrollRecordResponse>> getPayrollRecords(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID payrollPeriodId,
            @RequestParam(required = false) com.erp.hrm.payroll.entity.PayrollStatus status
    ) {

        PayrollSearchCriteria criteria = new PayrollSearchCriteria(
                employeeId,
                payrollPeriodId,
                status
        );

        return ResponseEntity.ok(
                payrollService.getPayrollRecords(criteria)
        );
    }
}