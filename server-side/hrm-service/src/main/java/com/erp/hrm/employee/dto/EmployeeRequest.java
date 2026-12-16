package com.erp.hrm.employee.dto;

import com.erp.hrm.employee.entity.EmploymentType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record EmployeeRequest(

        @NotBlank
        @Size(max = 30)
        String employeeCode,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name cannot exceed 100 characters")
        @Pattern(
                regexp = "^[\\p{L}][\\p{L} '\\-]*$",
                message = "First name must contain letters only"
        )
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name cannot exceed 100 characters")
        @Pattern(
                regexp = "^[\\p{L}][\\p{L} '\\-]*$",
                message = "Last name must contain letters only"
        )
        String lastName,

        @Past
        LocalDate birthDate,

        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @Size(max = 20)
        String phoneNumber,

        @NotNull
        LocalDate hireDate,

        @NotNull
        EmploymentType employmentType,

        UUID departmentId,

        UUID positionId,

        Boolean createAccount

) {
}