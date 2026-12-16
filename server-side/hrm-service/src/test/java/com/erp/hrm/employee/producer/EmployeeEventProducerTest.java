package com.erp.hrm.employee.producer;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.employee.entity.EmploymentStatus;
// import com.erp.hrm.employee.producer.EmployeeEventProducer;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.kafka.event.employee.EmployeeStatusChangedEvent;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.SendResult;

class EmployeeEventProducerTest {

    @Test
    void publishesStatusChangeAndReturnsKafkaResult() {
        KafkaEventPublisher kafkaEventPublisher =
                org.mockito.Mockito.mock(KafkaEventPublisher.class);
        EmployeeEventProducer producer =
                new EmployeeEventProducer(kafkaEventPublisher);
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

        when(kafkaEventPublisher.publish(
                "hrm.employee.status-changed",
                employeeId,
                event
        )).thenReturn(sendResult);

        assertSame(sendResult, producer.publishEmployeeStatusChanged(event));
        verify(kafkaEventPublisher).publish(
                "hrm.employee.status-changed",
                employeeId,
                event
        );
    }

    @Test
    void publishesActivationDeactivationAndTerminationEvents() {
        KafkaEventPublisher kafkaEventPublisher =
                org.mockito.Mockito.mock(KafkaEventPublisher.class);
        EmployeeEventProducer producer =
                new EmployeeEventProducer(kafkaEventPublisher);
        UUID employeeId = UUID.randomUUID();
        EmployeeStatusChangedEvent activatedEvent = new EmployeeStatusChangedEvent(
                UUID.randomUUID(),
                employeeId,
                "EMP-001",
                EmploymentStatus.INACTIVE,
                EmploymentStatus.ACTIVE,
                Instant.now()
        );
        EmployeeStatusChangedEvent deactivatedEvent = new EmployeeStatusChangedEvent(
                UUID.randomUUID(),
                employeeId,
                "EMP-001",
                EmploymentStatus.ACTIVE,
                EmploymentStatus.INACTIVE,
                Instant.now()
        );
        EmployeeStatusChangedEvent terminatedEvent = new EmployeeStatusChangedEvent(
                UUID.randomUUID(),
                employeeId,
                "EMP-001",
                EmploymentStatus.ACTIVE,
                EmploymentStatus.TERMINATED,
                Instant.now()
        );
        CompletableFuture<SendResult<String, Object>> sendResult =
                new CompletableFuture<>();

        when(kafkaEventPublisher.publish(
                "hrm.employee.activated",
                employeeId,
                activatedEvent
        )).thenReturn(sendResult);
        when(kafkaEventPublisher.publish(
                "hrm.employee.deactivated",
                employeeId,
                deactivatedEvent
        )).thenReturn(sendResult);
        when(kafkaEventPublisher.publish(
                "hrm.employee.terminated",
                employeeId,
                terminatedEvent
        )).thenReturn(sendResult);

        assertSame(sendResult, producer.publishEmployeeActivated(activatedEvent));
        assertSame(sendResult, producer.publishEmployeeDeactivated(deactivatedEvent));
        assertSame(sendResult, producer.publishEmployeeTerminated(terminatedEvent));

        verify(kafkaEventPublisher).publish(
                "hrm.employee.activated",
                employeeId,
                activatedEvent
        );
        verify(kafkaEventPublisher).publish(
                "hrm.employee.deactivated",
                employeeId,
                deactivatedEvent
        );
        verify(kafkaEventPublisher).publish(
                "hrm.employee.terminated",
                employeeId,
                terminatedEvent
        );
    }
}
