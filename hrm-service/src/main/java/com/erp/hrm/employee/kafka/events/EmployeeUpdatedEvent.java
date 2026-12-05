package com.erp.hrm.employee.kafka.events;

import com.erp.hrm.employee.entity.Employee;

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
) {

    public static EmployeeUpdatedEvent from(Employee employee) {
        return new EmployeeUpdatedEvent(
                UUID.randomUUID(),
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartmentId(),
                employee.getPositionId(),
                Instant.now()
        );
    }
}
