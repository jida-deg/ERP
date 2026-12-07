package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.PayrollPeriodStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record PayrollPeriodResponse(

        UUID id,
        String periodName,
        LocalDate startDate,
        LocalDate endDate,
        PayrollPeriodStatus status,
        LocalDateTime processedAt,
        LocalDateTime approvedAt,
        UUID approvedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}