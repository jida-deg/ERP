package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.PositionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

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

        PositionEvent event = objectMapper.readValue(payload, PositionEvent.class);
        logger.info(
                "Consumed position event from topic {}: eventId={}, positionId={}",
                topic,
                event.eventId(),
                event.positionId()
        );
    }
}
