package com.erp.hrm.kafka.event;

import com.erp.hrm.position.entity.PositionStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PositionEvent(
        UUID eventId,
        UUID positionId,
        String positionCode,
        String name,
        String description,
        PositionStatus status,
        Instant occurredAt
) {
}
