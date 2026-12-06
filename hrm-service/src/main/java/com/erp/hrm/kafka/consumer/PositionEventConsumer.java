package com.erp.hrm.kafka.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.erp.hrm.kafka.event.position.PositionCreatedEvent;
import com.erp.hrm.kafka.event.position.PositionDeletedEvent;
import com.erp.hrm.kafka.event.position.PositionUpdatedEvent;

import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class PositionEventConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(PositionEventConsumer.class);

    private final ObjectMapper objectMapper;

    public PositionEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topicPattern = "^hrm\\.position\\..+$",
            groupId = "hrm-position-consumer"
    )
    public void consume(
            String payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        EventIdentity event = switch (topic) {
            case "hrm.position.created" -> {
                PositionCreatedEvent positionEvent =
                        objectMapper.readValue(payload, PositionCreatedEvent.class);
                yield new EventIdentity(
                        positionEvent.eventId(),
                        positionEvent.positionId()
                );
            }
            case "hrm.position.updated" -> {
                PositionUpdatedEvent positionEvent =
                        objectMapper.readValue(payload, PositionUpdatedEvent.class);
                yield new EventIdentity(
                        positionEvent.eventId(),
                        positionEvent.positionId()
                );
            }
            case "hrm.position.deleted" -> {
                PositionDeletedEvent positionEvent =
                        objectMapper.readValue(payload, PositionDeletedEvent.class);
                yield new EventIdentity(
                        positionEvent.eventId(),
                        positionEvent.positionId()
                );
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported position event topic: " + topic
            );
        };

        logger.info(
                "Consumed position event from topic {}: eventId={}, positionId={}",
                topic,
                event.eventId(),
                event.positionId()
        );
    }

    private record EventIdentity(UUID eventId, UUID positionId) {
    }
}
