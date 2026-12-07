package com.erp.hrm.position.kafka.producer;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.kafka.event.position.PositionCreatedEvent;
import com.erp.hrm.kafka.event.position.PositionDeletedEvent;
import com.erp.hrm.kafka.event.position.PositionUpdatedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.position.producer.PositionEventProducer;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.SendResult;

class PositionEventProducerTest {

    @Test
    void publishesPositionCreatedEventToPositionTopicWithUuidKey() {
        KafkaEventPublisher publisher = org.mockito.Mockito.mock(KafkaEventPublisher.class);
        PositionEventProducer producer = new PositionEventProducer(publisher);
        UUID positionId = UUID.randomUUID();
        PositionCreatedEvent event = new PositionCreatedEvent(
                UUID.randomUUID(),
                positionId,
                "POS-001",
                "Analyst",
                null,
                null,
                Instant.now()
        );
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();
        when(publisher.publish("hrm.position.created", positionId, event))
                .thenReturn(sendResult);

        assertSame(sendResult, producer.publishPositionCreated(event));

        verify(publisher).publish("hrm.position.created", positionId, event);
    }

    @Test
    void publishesPositionUpdatedEventToPositionTopicWithUuidKey() {
        KafkaEventPublisher publisher = org.mockito.Mockito.mock(KafkaEventPublisher.class);
        PositionEventProducer producer = new PositionEventProducer(publisher);
        UUID positionId = UUID.randomUUID();
        PositionUpdatedEvent event = new PositionUpdatedEvent(
                UUID.randomUUID(),
                positionId,
                "POS-001",
                "Analyst",
                null,
                null,
                Instant.now()
        );
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();
        when(publisher.publish("hrm.position.updated", positionId, event))
                .thenReturn(sendResult);

        assertSame(sendResult, producer.publishPositionUpdated(event));

        verify(publisher).publish("hrm.position.updated", positionId, event);
    }

    @Test
    void publishesPositionDeletedEventToPositionTopicWithUuidKey() {
        KafkaEventPublisher publisher = org.mockito.Mockito.mock(KafkaEventPublisher.class);
        PositionEventProducer producer = new PositionEventProducer(publisher);
        UUID positionId = UUID.randomUUID();
        PositionDeletedEvent event = new PositionDeletedEvent(
                UUID.randomUUID(),
                positionId,
                "POS-001",
                Instant.now()
        );
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();
        when(publisher.publish("hrm.position.deleted", positionId, event))
                .thenReturn(sendResult);

        assertSame(sendResult, producer.publishPositionDeleted(event));

        verify(publisher).publish("hrm.position.deleted", positionId, event);
    }
}
