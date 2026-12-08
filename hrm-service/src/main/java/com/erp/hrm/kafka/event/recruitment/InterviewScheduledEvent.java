package com.erp.hrm.kafka.event.recruitment;

import com.erp.hrm.recruitment.entity.InterviewType;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

public record InterviewScheduledEvent(
        UUID eventId,
        UUID interviewId,
        UUID applicationId,
        UUID candidateId,
        UUID vacancyId,
        UUID interviewerId,
        LocalDateTime interviewDate,
        InterviewType interviewType,
        Instant occurredAt
) {
}