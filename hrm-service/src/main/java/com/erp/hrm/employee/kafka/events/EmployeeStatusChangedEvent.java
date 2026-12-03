package com.erp.hrm.employee.kafka.events;

import com.erp.hrm.employee.entity.EmploymentStatus;
import java.time.Instant;
import java.util.UUID;

public record EmployeeStatusChangedEvent(

        UUID eventId,

        UUID employeeId,

        String employeeCode,

        EmploymentStatus previousStatus,

        EmploymentStatus newStatus,

        Instant occurredAt

) {}