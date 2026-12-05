package com.erp.hrm.employee.kafka.producer;

import com.erp.hrm.employee.kafka.events.EmployeeRegisteredEvent;
import com.erp.hrm.employee.kafka.events.EmployeeStatusChangedEvent;
import com.erp.hrm.employee.kafka.events.EmployeeUpdatedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;

import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class EmployeeEventProducer {

    private static final String EMPLOYEE_REGISTERED_TOPIC =
            "hrm.employee.registered";

    private static final String EMPLOYEE_UPDATED_TOPIC =
            "hrm.employee.updated";

    private static final String EMPLOYEE_STATUS_CHANGED_TOPIC =
            "hrm.employee.status-changed";

    private final KafkaEventPublisher kafkaEventPublisher;

    public EmployeeEventProducer(KafkaEventPublisher kafkaEventPublisher) {
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    // Publish employee registration event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeRegistered(
            EmployeeRegisteredEvent event) {

        return kafkaEventPublisher.publish(
                EMPLOYEE_REGISTERED_TOPIC,
                event.employeeId(),
                event
        );
    }

    // Publish employee updated event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeUpdated(
            EmployeeUpdatedEvent event) {

        return kafkaEventPublisher.publish(
                EMPLOYEE_UPDATED_TOPIC,
                event.employeeId(),
                event
        );
    }

    // Publish employee status changed event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeStatusChanged(
            EmployeeStatusChangedEvent event) {

        return kafkaEventPublisher.publish(
                EMPLOYEE_STATUS_CHANGED_TOPIC,
                event.employeeId(),
                event
        );
    }
}
