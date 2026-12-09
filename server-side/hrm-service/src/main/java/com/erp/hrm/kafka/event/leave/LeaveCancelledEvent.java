package com.erp.hrm.kafka.event.leave;

import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveCancelledEvent(
        UUID leaveRequestId,
        UUID employeeId,
        LocalDateTime cancelledAt
) {}