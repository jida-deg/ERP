package com.erp.hrm.employee.kafka.producer;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.kafka.events.EmployeeStatusChangedEvent;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class EmployeeEventProducerTest {

    @Test
    @SuppressWarnings("unchecked")
    void publishesStatusChangeAndReturnsKafkaResult() {
        KafkaTemplate<String, Object> kafkaTemplate =
                (KafkaTemplate<String, Object>) org.mockito.Mockito.mock(KafkaTemplate.class);
        EmployeeEventProducer producer = new EmployeeEventProducer(kafkaTemplate);
        UUID employeeId = UUID.randomUUID();
        EmployeeStatusChangedEvent event = new EmployeeStatusChangedEvent(
                UUID.randomUUID(),
                employeeId,
                "EMP-001",
                EmploymentStatus.ACTIVE,
                EmploymentStatus.INACTIVE,
                Instant.now()
        );
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();

        when(kafkaTemplate.send(
                "hrm.employee.status-changed",
                employeeId.toString(),
                event
        )).thenReturn(sendResult);

        assertSame(sendResult, producer.publishEmployeeStatusChanged(event));
        verify(kafkaTemplate).send(
                "hrm.employee.status-changed",
                employeeId.toString(),
                event
        );
    }
}
