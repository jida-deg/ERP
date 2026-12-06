package com.erp.hrm.kafka.event.employment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentContractCreatedEvent(
        UUID contractId,
        UUID employeeId,
        String contractNumber,
        String contractType,
        String employmentType,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime occurredAt
) {}