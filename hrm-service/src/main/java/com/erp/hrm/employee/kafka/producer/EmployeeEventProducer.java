package com.erp.hrm.employee.kafka.producer;

import com.erp.hrm.employee.kafka.events.EmployeeRegisteredEvent;
import com.erp.hrm.employee.kafka.events.EmployeeStatusChangedEvent;
import com.erp.hrm.employee.kafka.events.EmployeeUpdatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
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

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EmployeeEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Publish employee registration event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeRegistered(
            EmployeeRegisteredEvent event) {

        return kafkaTemplate.send(
                EMPLOYEE_REGISTERED_TOPIC,
                event.employeeId().toString(),
                event
        );
    }

    // Publish employee updated event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeUpdated(
            EmployeeUpdatedEvent event) {

        return kafkaTemplate.send(
                EMPLOYEE_UPDATED_TOPIC,
                event.employeeId().toString(),
                event
        );
    }

    // Publish employee status changed event
    public CompletableFuture<SendResult<String, Object>> publishEmployeeStatusChanged(
            EmployeeStatusChangedEvent event) {

        return kafkaTemplate.send(
                EMPLOYEE_STATUS_CHANGED_TOPIC,
                event.employeeId().toString(),
                event
        );
    }
}
