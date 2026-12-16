package com.erp.hrm.employee.dto;

import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.entity.EmploymentType;
import com.erp.hrm.employee.entity.EmployeeAccountStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record EmployeeResponse(

        UUID id,

        String employeeCode,

        String firstName,

        String lastName,

        LocalDate birthDate,

        String email,

        String phoneNumber,

        LocalDate hireDate,

        EmploymentStatus employmentStatus,

        EmploymentType employmentType,

        UUID departmentId,

        UUID positionId,

        String keycloakUserId,

        EmployeeAccountStatus accountStatus,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}