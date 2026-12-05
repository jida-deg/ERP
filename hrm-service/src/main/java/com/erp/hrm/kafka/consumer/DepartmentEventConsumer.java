package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.DepartmentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class DepartmentEventConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(DepartmentEventConsumer.class);

    private final ObjectMapper objectMapper;

    public DepartmentEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topicPattern = "^hrm\\.department\\..+$",
            groupId = "hrm-department-consumer"
    )
    public void consume(
            String payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        DepartmentEvent event = objectMapper.readValue(payload, DepartmentEvent.class);
        logger.info(
                "Consumed department event from topic {}: eventId={}, departmentId={}",
                topic,
                event.eventId(),
                event.departmentId()
        );
    }
}
