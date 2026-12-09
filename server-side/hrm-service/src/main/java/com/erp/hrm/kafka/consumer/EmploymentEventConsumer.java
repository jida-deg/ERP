package com.erp.hrm.kafka.consumer;

import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmploymentEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "hrm.employee.status-changed",
            groupId = "hrm-employment-group"
    )
    public void consumeEmployeeStatusChanged(String payload) {
        EmployeeStatusChangedEvent event =
                objectMapper.readValue(payload, EmployeeStatusChangedEvent.class);

        log.info(
                "Received employee status change for employment processing. "
                        + "Employee ID: {}, Previous status: {}, New status: {}",
                event.employeeId(),
                event.previousStatus(),
                event.newStatus()
        );
    }
}
