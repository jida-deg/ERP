package com.erp.hrm.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AttendanceEventConsumer {

    @KafkaListener(
            topics = "hrm.employee.status-changed",
            groupId = "hrm-attendance-group"
    )
    public void consumeEmployeeStatusChanged(String message) {

        // Process employee status changes here.
        // Use a typed event DTO when the event contract is finalized.

        System.out.println(
                "Received employee status event: " + message
        );
    }
}