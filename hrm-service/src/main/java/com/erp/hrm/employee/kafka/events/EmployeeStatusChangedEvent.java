package com.erp.hrm.employee.kafka.events;

import com.erp.hrm.employee.entity.Employee;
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
) {

    public static EmployeeStatusChangedEvent from(
            Employee employee,
            EmploymentStatus previousStatus) {
        return new EmployeeStatusChangedEvent(
                UUID.randomUUID(),
                employee.getId(),
                employee.getEmployeeCode(),
                previousStatus,
                employee.getEmploymentStatus(),
                Instant.now()
        );
    }
}
