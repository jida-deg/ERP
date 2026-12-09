package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.PayrollStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PayrollRecordResponse(

        UUID id,

        UUID payrollPeriodId,
        String periodName,

        UUID employeeId,
        String employeeCode,
        String employeeName,

        BigDecimal basicSalary,
        BigDecimal totalEarnings,
        BigDecimal totalDeductions,
        BigDecimal netSalary,

        String currency,
        PayrollStatus status,

        LocalDateTime processedAt,
        LocalDateTime createdAt

) {}