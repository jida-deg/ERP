package com.erp.hrm.kafka.event.recruitment;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record VacancyPublishedEvent(
        UUID eventId,
        UUID vacancyId,
        String vacancyCode,
        String title,
        UUID departmentId,
        LocalDate applicationDeadline,
        Instant occurredAt
) {
}