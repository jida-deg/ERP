package com.erp.hrm.kafka.consumer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

class KafkaEventConsumersTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void consumesEmployeeEventJson() {
        EmployeeEventConsumer consumer = new EmployeeEventConsumer(objectMapper);

        assertDoesNotThrow(() -> consumer.consume(
                """
                        {"eventId":"d83c2190-5d28-4c18-b968-495edb0c209e",
                         "employeeId":"da221590-5e15-4fdb-8f72-47b6e230a971",
                         "employeeCode":"EMP-001"}
                        """,
                "hrm.employee.registered"
        ));
    }

    @Test
    void consumesDepartmentEventJson() {
        DepartmentEventConsumer consumer =
                new DepartmentEventConsumer(objectMapper);

        assertDoesNotThrow(() -> consumer.consume(
                """
                        {"eventId":"d83c2190-5d28-4c18-b968-495edb0c209e",
                         "departmentId":"da221590-5e15-4fdb-8f72-47b6e230a971",
                         "departmentCode":"DEP-001"}
                        """,
                "hrm.department.created"
        ));
    }

    @Test
    void consumesPositionEventJson() {
        PositionEventConsumer consumer = new PositionEventConsumer(objectMapper);

        assertDoesNotThrow(() -> consumer.consume(
                """
                        {"eventId":"d83c2190-5d28-4c18-b968-495edb0c209e",
                         "positionId":"da221590-5e15-4fdb-8f72-47b6e230a971",
                         "positionCode":"POS-001"}
                        """,
                "hrm.position.created"
        ));
    }

    @Test
    void consumesUpdatedAndDeletedPositionEventJson() {
        PositionEventConsumer consumer = new PositionEventConsumer(objectMapper);
        String payload = """
                {"eventId":"d83c2190-5d28-4c18-b968-495edb0c209e",
                 "positionId":"da221590-5e15-4fdb-8f72-47b6e230a971"}
                """;

        assertDoesNotThrow(() -> consumer.consume(payload, "hrm.position.updated"));
        assertDoesNotThrow(() -> consumer.consume(payload, "hrm.position.deleted"));
    }

    @Test
    void propagatesMalformedEventJson() {
        EmployeeEventConsumer consumer = new EmployeeEventConsumer(objectMapper);

        assertThrows(
                JacksonException.class,
                () -> consumer.consume("{invalid json", "hrm.employee.registered")
        );
    }
}
