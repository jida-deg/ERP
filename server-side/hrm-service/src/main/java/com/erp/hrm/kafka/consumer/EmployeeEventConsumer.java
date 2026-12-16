package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.employee.EmployeeRegisteredEvent;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import com.erp.hrm.kafka.event.employee.EmployeeUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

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

        EventIdentity event = switch (topic) {
            case "hrm.employee.registered" -> {
                EmployeeRegisteredEvent employeeEvent =
                        objectMapper.readValue(payload, EmployeeRegisteredEvent.class);
                yield new EventIdentity(
                        employeeEvent.eventId(),
                        employeeEvent.employeeId()
                );
            }
            case "hrm.employee.updated" -> {
                EmployeeUpdatedEvent employeeEvent =
                        objectMapper.readValue(payload, EmployeeUpdatedEvent.class);
                yield new EventIdentity(
                        employeeEvent.eventId(),
                        employeeEvent.employeeId()
                );
            }
            case "hrm.employee.status-changed",
                    "hrm.employee.activated",
                    "hrm.employee.deactivated",
                    "hrm.employee.terminated" -> {
                EmployeeStatusChangedEvent employeeEvent =
                        objectMapper.readValue(payload, EmployeeStatusChangedEvent.class);
                yield new EventIdentity(
                        employeeEvent.eventId(),
                        employeeEvent.employeeId()
                );
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported employee event topic: " + topic
            );
        };

        logger.info(
                "Consumed employee event from topic {}: eventId={}, employeeId={}",
                topic,
                event.eventId(),
                event.employeeId()
        );
    }

    private record EventIdentity(UUID eventId, UUID employeeId) {
    }
}
