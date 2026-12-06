package com.erp.hrm.employment.controller;

import com.erp.hrm.employment.dto.EmploymentContractRequest;
import com.erp.hrm.employment.dto.EmploymentContractResponse;
import com.erp.hrm.employment.dto.EmploymentHistoryResponse;
import com.erp.hrm.employment.dto.EmploymentSearchCriteria;
import com.erp.hrm.employment.entity.ContractStatus;
import com.erp.hrm.employment.service.EmploymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employment")
@RequiredArgsConstructor
public class EmploymentController {

    private final EmploymentService employmentService;

    // ==========================================
    // CREATE EMPLOYMENT CONTRACT
    // ==========================================

    @PostMapping("/contracts")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<EmploymentContractResponse> createContract(
            @Valid @RequestBody EmploymentContractRequest request) {

        EmploymentContractResponse response =
                employmentService.createContract(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==========================================
    // UPDATE DRAFT CONTRACT
    // ==========================================

    @PutMapping("/contracts/{contractId}")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<EmploymentContractResponse> updateContract(
            @PathVariable UUID contractId,
            @Valid @RequestBody EmploymentContractRequest request) {

        return ResponseEntity.ok(
                employmentService.updateContract(contractId, request)
        );
    }

    // ==========================================
    // GET CONTRACT BY ID
    // ==========================================

    @GetMapping("/contracts/{contractId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<EmploymentContractResponse> getContractById(
            @PathVariable UUID contractId) {

        return ResponseEntity.ok(
                employmentService.getContractById(contractId)
        );
    }

    // ==========================================
    // GET ALL CONTRACTS WITH FILTERS
    // ==========================================

    @GetMapping("/contracts")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Page<EmploymentContractResponse>> getAllContracts(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false)
            com.erp.hrm.employment.entity.ContractType contractType,
            @RequestParam(required = false)
            com.erp.hrm.employment.entity.EmploymentType employmentType,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {

        EmploymentSearchCriteria criteria = new EmploymentSearchCriteria(
                employeeId,
                status,
                contractType,
                employmentType,
                startDate,
                endDate
        );

        return ResponseEntity.ok(
                employmentService.getAllContracts(criteria, pageable)
        );
    }

    // ==========================================
    // GET EMPLOYEE CONTRACTS
    // ==========================================

    @GetMapping("/employees/{employeeId}/contracts")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<EmploymentContractResponse>>
    getEmployeeContracts(@PathVariable UUID employeeId) {

        return ResponseEntity.ok(
                employmentService.getEmployeeContracts(employeeId)
        );
    }

    // ==========================================
    // CHANGE CONTRACT STATUS
    // ==========================================

    @PatchMapping("/contracts/{contractId}/status")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<EmploymentContractResponse> updateContractStatus(
            @PathVariable UUID contractId,
            @RequestParam ContractStatus status,
            @AuthenticationPrincipal Jwt jwt) {

        UUID changedBy = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok(
                employmentService.updateContractStatus(
                        contractId,
                        status,
                        changedBy
                )
        );
    }

    // ==========================================
    // DELETE DRAFT CONTRACT
    // ==========================================

    @DeleteMapping("/contracts/{contractId}")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ResponseEntity<Void> deleteDraftContract(
            @PathVariable UUID contractId) {

        employmentService.deleteDraftContract(contractId);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // GET EMPLOYEE EMPLOYMENT HISTORY
    // ==========================================

    @GetMapping("/employees/{employeeId}/history")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<EmploymentHistoryResponse>>
    getEmployeeEmploymentHistory(@PathVariable UUID employeeId) {

        return ResponseEntity.ok(
                employmentService.getEmployeeEmploymentHistory(employeeId)
        );
    }

    // ==========================================
    // GET CONTRACT HISTORY
    // ==========================================

    @GetMapping("/contracts/{contractId}/history")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<List<EmploymentHistoryResponse>>
    getContractEmploymentHistory(@PathVariable UUID contractId) {

        return ResponseEntity.ok(
                employmentService.getContractEmploymentHistory(contractId)
        );
    }
}