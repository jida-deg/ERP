package com.erp.hrm.leave.dto;

import com.erp.hrm.leave.entity.LeaveStatus;

import java.time.LocalDate;
import java.util.UUID;

public record LeaveSearchCriteria(
        UUID employeeId,
        UUID leaveTypeId,
        LeaveStatus status,
        LocalDate startDate,
        LocalDate endDate
) {
}
