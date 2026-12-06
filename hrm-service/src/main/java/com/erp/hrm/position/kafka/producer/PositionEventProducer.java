package com.erp.hrm.position.kafka.producer;

import com.erp.hrm.kafka.event.position.PositionCreatedEvent;
import com.erp.hrm.kafka.event.position.PositionDeletedEvent;
import com.erp.hrm.kafka.event.position.PositionUpdatedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;

import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class PositionEventProducer {

    private static final String POSITION_CREATED_TOPIC = "hrm.position.created";
    private static final String POSITION_UPDATED_TOPIC = "hrm.position.updated";
    private static final String POSITION_DELETED_TOPIC = "hrm.position.deleted";

    private final KafkaEventPublisher kafkaEventPublisher;

    public PositionEventProducer(KafkaEventPublisher kafkaEventPublisher) {
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    public CompletableFuture<SendResult<String, Object>> publishPositionCreated(
            PositionCreatedEvent event) {
        return kafkaEventPublisher.publish(
                POSITION_CREATED_TOPIC,
                event.positionId(),
                event
        );
    }

    public CompletableFuture<SendResult<String, Object>> publishPositionUpdated(
            PositionUpdatedEvent event) {
        return kafkaEventPublisher.publish(
                POSITION_UPDATED_TOPIC,
                event.positionId(),
                event
        );
    }

    public CompletableFuture<SendResult<String, Object>> publishPositionDeleted(
            PositionDeletedEvent event) {
        return kafkaEventPublisher.publish(
                POSITION_DELETED_TOPIC,
                event.positionId(),
                event
        );
    }
}