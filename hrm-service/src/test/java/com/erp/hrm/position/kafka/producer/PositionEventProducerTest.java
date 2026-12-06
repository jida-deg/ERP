package com.erp.hrm.position.kafka.producer;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.kafka.event.position.PositionCreatedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.position.producer.PositionEventProducer;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.SendResult;

class PositionEventProducerTest {

    @Test
//   @SuppressWarnings("unchecked")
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

        producer.publishPositionCreated(event);

        verify(publisher).publish("hrm.position.created", positionId, event);
    }
}
