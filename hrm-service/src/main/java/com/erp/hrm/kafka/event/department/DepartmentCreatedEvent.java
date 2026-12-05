package com.erp.hrm.kafka.event.department;

import com.erp.hrm.department.entity.Department;
import com.erp.hrm.department.entity.DepartmentStatus;

import java.time.Instant;
import java.util.UUID;

public record DepartmentCreatedEvent(
        UUID eventId,
        UUID departmentId,
        String departmentCode,
        String name,
        String description,
        UUID parentDepartmentId,
        DepartmentStatus status,
        Instant occurredAt
) {

    public static DepartmentCreatedEvent from(Department department) {
        return new DepartmentCreatedEvent(
                UUID.randomUUID(),
                department.getId(),
                department.getDepartmentCode(),
                department.getName(),
                department.getDescription(),
                department.getParentDepartment() == null
                        ? null
                        : department.getParentDepartment().getId(),
                department.getStatus(),
                Instant.now()
        );
    }
}
