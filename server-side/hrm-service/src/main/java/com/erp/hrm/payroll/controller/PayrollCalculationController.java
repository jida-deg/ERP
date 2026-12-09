package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.service.PayrollCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/calculations")
@RequiredArgsConstructor
public class PayrollCalculationController {

    private final PayrollCalculationService payrollCalculationService;

    // Calculate payroll for all eligible employees in a period
    @PostMapping("/periods/{payrollPeriodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public void calculatePayroll(
            @PathVariable UUID payrollPeriodId) {

        payrollCalculationService.calculatePayroll(payrollPeriodId);
    }

    // Calculate payroll for one employee
    @PostMapping("/periods/{payrollPeriodId}/employees/{employeeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public void calculateEmployeePayroll(
            @PathVariable UUID payrollPeriodId,
            @PathVariable UUID employeeId) {

        payrollCalculationService.calculateEmployeePayroll(
                payrollPeriodId,
                employeeId
        );
    }

    // Recalculate an existing payroll record
    @PostMapping("/records/{payrollRecordId}/recalculate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public void recalculatePayroll(
            @PathVariable UUID payrollRecordId) {

        payrollCalculationService.recalculatePayroll(payrollRecordId);
    }
}