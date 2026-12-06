package com.erp.hrm.kafka.event.employment;

import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentContractRenewedEvent(
        UUID contractId,
        UUID employeeId,
        String contractNumber,
        UUID renewedBy,
        LocalDateTime renewedAt
) {}