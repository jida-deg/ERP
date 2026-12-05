package com.erp.hrm.department.kafka.event;

import com.erp.hrm.department.entity.Department;

import java.time.Instant;
import java.util.UUID;

public record DepartmentDeletedEvent(
        UUID eventId,
        UUID departmentId,
        String departmentCode,
        Instant occurredAt
) {

    public static DepartmentDeletedEvent from(Department department) {
        return new DepartmentDeletedEvent(
                UUID.randomUUID(),
                department.getId(),
                department.getDepartmentCode(),
                Instant.now()
        );
    }
}
