package com.erp.hrm.payroll.service;

import java.util.UUID;

public interface PayrollCalculationService {

    /**
     * Calculate payroll for all eligible employees
     * in a payroll period.
     */
    void calculatePayroll(UUID payrollPeriodId);

    /**
     * Calculate payroll for one employee
     * in a specific payroll period.
     */
    void calculateEmployeePayroll(
            UUID payrollPeriodId,
            UUID employeeId
    );

    /**
     * Recalculate an existing payroll record
     * while it is still in DRAFT status.
     */
    void recalculatePayroll(UUID payrollRecordId);
}