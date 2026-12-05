package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.EmployeeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class EmployeeEventConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeEventConsumer.class);

    private final ObjectMapper objectMapper;

    public EmployeeEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topicPattern = "^hrm\\.employee\\..+$",
            groupId = "hrm-employee-consumer"
    )
    public void consume(
            String payload,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {

        EmployeeEvent event = objectMapper.readValue(payload, EmployeeEvent.class);
        logger.info(
                "Consumed employee event from topic {}: eventId={}, employeeId={}",
                topic,
                event.eventId(),
                event.employeeId()
        );
    }
}
