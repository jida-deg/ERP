package com.erp.hrm.position.kafka.event;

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
                position.getName(),
                position.getDescription(),
                position.getStatus(),
                Instant.now()
        );
    }
}