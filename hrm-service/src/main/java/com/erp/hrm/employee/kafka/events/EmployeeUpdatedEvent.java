package com.erp.hrm.employee.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record EmployeeUpdatedEvent(

        UUID eventId,

        UUID employeeId,

        String employeeCode,

        String firstName,

        String lastName,

        String email,

        UUID departmentId,

        UUID positionId,

        Instant occurredAt

) {}