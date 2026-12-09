package com.erp.hrm.kafka.event.attendance;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AttendanceCheckedOutEvent(
        UUID attendanceId,
        UUID employeeId,
        LocalDateTime checkIn,
        LocalDateTime checkOut,
        BigDecimal workingHours,
        BigDecimal overtimeHours,
        LocalDateTime occurredAt
) {}