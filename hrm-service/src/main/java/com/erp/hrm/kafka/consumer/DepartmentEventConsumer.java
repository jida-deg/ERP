package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.department.DepartmentCreatedEvent;
import com.erp.hrm.kafka.event.department.DepartmentDeletedEvent;
import com.erp.hrm.kafka.event.department.DepartmentUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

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

        EventIdentity event = switch (topic) {
            case "hrm.department.created" -> {
                DepartmentCreatedEvent departmentEvent =
                        objectMapper.readValue(payload, DepartmentCreatedEvent.class);
                yield new EventIdentity(
                        departmentEvent.eventId(),
                        departmentEvent.departmentId()
                );
            }
            case "hrm.department.updated" -> {
                DepartmentUpdatedEvent departmentEvent =
                        objectMapper.readValue(payload, DepartmentUpdatedEvent.class);
                yield new EventIdentity(
                        departmentEvent.eventId(),
                        departmentEvent.departmentId()
                );
            }
            case "hrm.department.deleted" -> {
                DepartmentDeletedEvent departmentEvent =
                        objectMapper.readValue(payload, DepartmentDeletedEvent.class);
                yield new EventIdentity(
                        departmentEvent.eventId(),
                        departmentEvent.departmentId()
                );
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported department event topic: " + topic
            );
        };

        logger.info(
                "Consumed department event from topic {}: eventId={}, departmentId={}",
                topic,
                event.eventId(),
                event.departmentId()
        );
    }

    private record EventIdentity(UUID eventId, UUID departmentId) {
    }
}
