package com.erp.hrm.kafka.event.leave;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveApprovedEvent(
        UUID leaveRequestId,
        UUID employeeId,
        UUID leaveTypeId,
        LocalDate startDate,
        LocalDate endDate,
        UUID approvedBy,
        LocalDateTime approvedAt
) {}