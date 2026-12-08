package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.dto.PayrollRecordResponse;
import com.erp.hrm.payroll.entity.PayrollStatus;
import com.erp.hrm.payroll.service.PayrollRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
// import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/records")
@RequiredArgsConstructor
public class PayrollRecordController {

    private final PayrollRecordService payrollRecordService;

    @GetMapping("/{recordId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<PayrollRecordResponse> getRecordById(
            @PathVariable UUID recordId) {

        return ResponseEntity.ok(
                payrollRecordService.getRecordById(recordId)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Page<PayrollRecordResponse>> getAllRecords(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID payrollPeriodId,
            @RequestParam(required = false) PayrollStatus status,
            @RequestParam(required = false) String currency,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                payrollRecordService.getAllRecords(
                        employeeId,
                        payrollPeriodId,
                        status,
                        currency,
                        pageable
                )
        );
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Page<PayrollRecordResponse>> getEmployeeRecords(
            @PathVariable UUID employeeId,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                payrollRecordService.getEmployeeRecords(
                        employeeId,
                        pageable
                )
        );
    }

    @GetMapping("/period/{payrollPeriodId}")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public ResponseEntity<Page<PayrollRecordResponse>> getPeriodRecords(
            @PathVariable UUID payrollPeriodId,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                payrollRecordService.getPeriodRecords(
                        payrollPeriodId,
                        pageable
                )
        );
    }
}