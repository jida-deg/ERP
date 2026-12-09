package com.erp.hrm.attendance.dto;

import com.erp.hrm.attendance.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.UUID;

public record AttendanceSearchCriteria(
        UUID employeeId,
        LocalDate startDate,
        LocalDate endDate,
        AttendanceStatus status
) {
}