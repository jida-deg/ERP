package com.erp.hrm.kafka.event;

import com.erp.hrm.department.entity.DepartmentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DepartmentEvent(
        UUID eventId,
        UUID departmentId,
        String departmentCode,
        String name,
        String description,
        UUID parentDepartmentId,
        DepartmentStatus status,
        Instant occurredAt
) {
}
