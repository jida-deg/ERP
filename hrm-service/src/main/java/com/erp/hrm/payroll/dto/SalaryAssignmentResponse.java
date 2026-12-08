package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.SalaryAssignmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record SalaryAssignmentResponse(

        UUID id,

        UUID employeeId,
        String employeeCode,
        String employeeName,

        UUID salaryStructureId,
        String salaryStructureName,
        String currency,

        LocalDate effectiveFrom,
        LocalDate effectiveTo,

        SalaryAssignmentStatus status,

        UUID assignedBy,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}