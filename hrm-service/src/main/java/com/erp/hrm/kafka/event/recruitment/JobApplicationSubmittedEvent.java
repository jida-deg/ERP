package com.erp.hrm.kafka.event.recruitment;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record JobApplicationSubmittedEvent(
        UUID eventId,
        UUID applicationId,
        UUID candidateId,
        UUID vacancyId,
        LocalDate applicationDate,
        Instant occurredAt
) {
}