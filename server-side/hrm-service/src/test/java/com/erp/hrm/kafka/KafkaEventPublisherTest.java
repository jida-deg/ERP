package com.erp.hrm.kafka;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import com.erp.hrm.kafka.publisher.KafkaEventPublisher;

class KafkaEventPublisherTest {

    @Test
    @SuppressWarnings("unchecked")
    void publishesEventAndReturnsKafkaResult() {
        KafkaTemplate<String, Object> kafkaTemplate =
                (KafkaTemplate<String, Object>) org.mockito.Mockito.mock(KafkaTemplate.class);
        KafkaEventPublisher publisher = new KafkaEventPublisher(kafkaTemplate);
        Object event = new Object();
        UUID key = UUID.randomUUID();
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();

        when(kafkaTemplate.send("hrm.test.event", key.toString(), event))
                .thenReturn(sendResult);

        assertSame(
                sendResult,
                publisher.publish("hrm.test.event", key, event)
        );
        verify(kafkaTemplate).send("hrm.test.event", key.toString(), event);
    }

    @Test
    @SuppressWarnings("unchecked")
    void preservesSynchronousKafkaFailureInReturnedFuture() {
        KafkaTemplate<String, Object> kafkaTemplate =
                (KafkaTemplate<String, Object>) org.mockito.Mockito.mock(KafkaTemplate.class);
        KafkaEventPublisher publisher = new KafkaEventPublisher(kafkaTemplate);
        UUID key = UUID.randomUUID();
        IllegalStateException failure = new IllegalStateException("Kafka unavailable");
        when(kafkaTemplate.send("hrm.test.event", key.toString(), "event"))
                .thenThrow(failure);

        CompletableFuture<SendResult<String, Object>> result =
                publisher.publish("hrm.test.event", key, "event");

        org.junit.jupiter.api.Assertions.assertSame(
                failure,
                org.junit.jupiter.api.Assertions.assertThrows(
                        java.util.concurrent.CompletionException.class,
                        result::join
                ).getCause()
        );
    }
}
