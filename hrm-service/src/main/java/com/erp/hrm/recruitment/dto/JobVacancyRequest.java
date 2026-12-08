package com.erp.hrm.recruitment.dto;

import com.erp.hrm.employment.entity.EmploymentType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record JobVacancyRequest(

        @NotBlank(message = "Vacancy code is required")
        @Size(max = 50)
        String vacancyCode,

        @NotBlank(message = "Job title is required")
        @Size(max = 150)
        String title,

        @NotBlank(message = "Job description is required")
        String description,

        @NotNull(message = "Department ID is required")
        UUID departmentId,

        UUID positionId,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @NotBlank(message = "Location is required")
        @Size(max = 150)
        String location,

        @NotNull
        @Min(value = 1, message = "At least one position is required")
        Integer numberOfPositions,

        @DecimalMin(value = "0.00", message = "Minimum salary cannot be negative")
        BigDecimal minimumSalary,

        @DecimalMin(value = "0.00", message = "Maximum salary cannot be negative")
        BigDecimal maximumSalary,

        @NotBlank
        @Size(min = 3, max = 3, message = "Currency must be a 3-letter code")
        String currency,

        @NotNull
        @Future(message = "Application deadline must be in the future")
        LocalDate applicationDeadline

) {
}