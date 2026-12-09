package com.erp.hrm.kafka.event.leave;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveRequestedEvent(
        UUID leaveRequestId,
        UUID employeeId,
        String employeeCode,
        UUID leaveTypeId,
        String leaveTypeName,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime occurredAt
) {}