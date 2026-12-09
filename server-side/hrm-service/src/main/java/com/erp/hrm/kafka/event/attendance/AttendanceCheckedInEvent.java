package com.erp.hrm.kafka.event.attendance;

import java.time.LocalDateTime;
import java.util.UUID;

public record AttendanceCheckedInEvent(
        UUID attendanceId,
        UUID employeeId,
        LocalDateTime checkIn,
        LocalDateTime occurredAt
) {}