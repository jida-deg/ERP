package com.erp.hrm.kafka.event.employment;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentContractActivatedEvent(
        UUID contractId,
        UUID employeeId,
        String contractNumber,
        UUID activatedBy,
        LocalDateTime activatedAt
) {}