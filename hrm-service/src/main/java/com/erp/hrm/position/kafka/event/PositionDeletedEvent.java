package com.erp.hrm.position.kafka.event;

import com.erp.hrm.position.entity.Position;

import java.time.Instant;
import java.util.UUID;

public record PositionDeletedEvent(
        UUID eventId,
        UUID positionId,
        String positionCode,
        Instant occurredAt
) {

    public static PositionDeletedEvent from(Position position) {
        return new PositionDeletedEvent(
                UUID.randomUUID(),
                position.getId(),
                position.getPositionCode(),
                Instant.now()
        );
    }
}