package com.erp.hrm.kafka.event.employment;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentStatusChangedEvent(
        UUID contractId,
        UUID employeeId,
        String previousStatus,
        String newStatus,
        UUID changedBy,
        LocalDateTime occurredAt
) {}