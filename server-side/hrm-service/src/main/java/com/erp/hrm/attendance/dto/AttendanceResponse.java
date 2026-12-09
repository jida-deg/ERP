package com.erp.hrm.attendance.dto;

import com.erp.hrm.attendance.entity.AttendanceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AttendanceResponse(
        UUID id,
        UUID employeeId,
        String employeeCode,
        LocalDate attendanceDate,
        LocalDateTime checkIn,
        LocalDateTime checkOut,
        String checkInRemarks,
        String checkOutRemarks,
        BigDecimal workingHours,
        BigDecimal overtimeHours,
        AttendanceStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
