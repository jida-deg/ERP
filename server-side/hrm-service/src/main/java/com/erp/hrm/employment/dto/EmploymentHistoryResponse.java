package com.erp.hrm.employment.dto;

import com.erp.hrm.employment.entity.EmploymentChangeType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentHistoryResponse(

        UUID id,

        UUID employeeId,

        String employeeCode,

        String employeeName,

        UUID contractId,

        EmploymentChangeType changeType,

        String previousValue,

        String newValue,

        LocalDate effectiveDate,

        String reason,

        UUID changedBy,

        LocalDateTime createdAt

) {}