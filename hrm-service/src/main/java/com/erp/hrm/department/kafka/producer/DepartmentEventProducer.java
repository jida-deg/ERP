package com.erp.hrm.department.kafka.producer;

import com.erp.hrm.department.kafka.event.DepartmentCreatedEvent;
import com.erp.hrm.department.kafka.event.DepartmentDeletedEvent;
import com.erp.hrm.department.kafka.event.DepartmentUpdatedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;

import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class DepartmentEventProducer {

    private static final String DEPARTMENT_CREATED_TOPIC =
            "hrm.department.created";
    private static final String DEPARTMENT_UPDATED_TOPIC =
            "hrm.department.updated";
    private static final String DEPARTMENT_DELETED_TOPIC =
            "hrm.department.deleted";

    private final KafkaEventPublisher kafkaEventPublisher;

    public DepartmentEventProducer(KafkaEventPublisher kafkaEventPublisher) {
        this.kafkaEventPublisher = kafkaEventPublisher;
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

        return kafkaEventPublisher.publish(
                topic,
                departmentId,
                event
        );
    }
}
