package com.erp.hrm.leave.dto;

import com.erp.hrm.leave.entity.LeaveStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveRequestResponse(

        UUID id,

        UUID employeeId,
        String employeeCode,
        String employeeName,

        UUID leaveTypeId,
        String leaveTypeName,

        LocalDate startDate,
        LocalDate endDate,

        BigDecimal totalDays,

        String reason,

        LeaveStatus status,

        UUID approvedBy,
        LocalDateTime approvedAt,

        String rejectionReason,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}