package com.erp.hrm.kafka.event;

import com.erp.hrm.employee.entity.EmploymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EmployeeEvent(
        UUID eventId,
        UUID employeeId,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        UUID departmentId,
        UUID positionId,
        EmploymentStatus previousStatus,
        EmploymentStatus newStatus,
        Instant occurredAt
) {
}
