package com.erp.hrm.department.kafka.producer;

import com.erp.hrm.department.kafka.event.DepartmentCreatedEvent;
import com.erp.hrm.department.kafka.event.DepartmentDeletedEvent;
import com.erp.hrm.department.kafka.event.DepartmentUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class DepartmentEventProducer {

    private static final Logger logger =
            LoggerFactory.getLogger(DepartmentEventProducer.class);

    private static final String DEPARTMENT_CREATED_TOPIC =
            "hrm.department.created";
    private static final String DEPARTMENT_UPDATED_TOPIC =
            "hrm.department.updated";
    private static final String DEPARTMENT_DELETED_TOPIC =
            "hrm.department.deleted";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DepartmentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publishDepartmentCreated(
            DepartmentCreatedEvent event) {

        return publish(
                DEPARTMENT_CREATED_TOPIC,
                event.departmentId(),
                event
        );
    }

    public CompletableFuture<SendResult<String, Object>> publishDepartmentUpdated(
            DepartmentUpdatedEvent event) {

        return publish(
                DEPARTMENT_UPDATED_TOPIC,
                event.departmentId(),
                event
        );
    }

    public CompletableFuture<SendResult<String, Object>> publishDepartmentDeleted(
            DepartmentDeletedEvent event) {

        return publish(
                DEPARTMENT_DELETED_TOPIC,
                event.departmentId(),
                event
        );
    }

    private CompletableFuture<SendResult<String, Object>> publish(
            String topic,
            UUID departmentId,
            Object event) {

        CompletableFuture<SendResult<String, Object>> result =
                kafkaTemplate.send(topic, departmentId.toString(), event);

        result.whenComplete((sendResult, exception) -> {
            if (exception != null) {
                logger.error(
                        "Failed to publish department event to topic {} for department {}",
                        topic,
                        departmentId,
                        exception
                );
            }
        });

        return result;
    }
}
