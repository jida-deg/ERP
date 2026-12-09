package com.erp.hrm.kafka.event.leave;

import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveRejectedEvent(
        UUID leaveRequestId,
        UUID employeeId,
        UUID rejectedBy,
        String rejectionReason,
        LocalDateTime rejectedAt
) {}