package com.erp.hrm.kafka.event.recruitment;

import com.erp.hrm.recruitment.entity.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record ApplicationStatusChangedEvent(
        UUID eventId,
        UUID applicationId,
        UUID candidateId,
        UUID vacancyId,
        ApplicationStatus previousStatus,
        ApplicationStatus newStatus,
        Instant occurredAt
) {
}