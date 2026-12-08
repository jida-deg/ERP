package com.erp.hrm.payroll.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;

import java.time.LocalDate;
import java.util.UUID;

public record SalaryAssignmentRequest(

        @NotNull(message = "Employee ID is required")
        UUID employeeId,

        @NotNull(message = "Salary structure ID is required")
        UUID salaryStructureId,

        @NotNull(message = "Effective from date is required")
        LocalDate effectiveFrom,

        LocalDate effectiveTo

) {
    @AssertTrue(message = "Effective to date must not be before effective from date")
    public boolean isEffectiveDateRangeValid() {
        return effectiveFrom == null
                || effectiveTo == null
                || !effectiveTo.isBefore(effectiveFrom);
    }
}