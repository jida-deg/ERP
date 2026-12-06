package com.erp.hrm.kafka.event.position;

import com.erp.hrm.position.entity.Position;
import com.erp.hrm.position.entity.PositionStatus;

import java.time.Instant;
import java.util.UUID;

public record PositionCreatedEvent(
        UUID eventId,
        UUID positionId,
        String positionCode,
        String name,
        String description,
        PositionStatus status,
        Instant occurredAt
) {

    public static PositionCreatedEvent from(Position position) {
        return new PositionCreatedEvent(
                UUID.randomUUID(),
                position.getId(),
                position.getPositionCode(),
                position.getTitle(),
                position.getDescription(),
                position.getStatus(),
                Instant.now()
        );
    }
}