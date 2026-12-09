package com.erp.hrm.kafka.event.attendance;

import com.erp.hrm.attendance.entity.AttendanceStatus;

import java.time.LocalDate;
import java.util.UUID;

public record AttendanceRecordedEvent(
        UUID attendanceId,
        UUID employeeId,
        LocalDate attendanceDate,
        AttendanceStatus status
) {}