package com.erp.hrm.kafka.event.employment;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentContractTerminatedEvent(
        UUID contractId,
        UUID employeeId,
        String contractNumber,
        UUID terminatedBy,
        LocalDateTime terminatedAt
) {}