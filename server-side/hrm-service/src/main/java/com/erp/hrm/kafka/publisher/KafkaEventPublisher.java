package com.erp.hrm.kafka.publisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class KafkaEventPublisher {

    private static final Logger logger =
            LoggerFactory.getLogger(KafkaEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publish(
            String topic,
            UUID key,
            Object event) {

        CompletableFuture<SendResult<String, Object>> result;
        try {
            result = kafkaTemplate.send(topic, key.toString(), event);
        } catch (RuntimeException exception) {
            logger.error(
                    "Failed to publish event to topic {} with key {}",
                    topic,
                    key,
                    exception
            );
            return CompletableFuture.failedFuture(exception);
        }

        result.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                logger.error(
                        "Failed to publish event to topic {} with key {}",
                        topic,
                        key,
                        exception
                );
            }
        });

        return result;
    }
}
