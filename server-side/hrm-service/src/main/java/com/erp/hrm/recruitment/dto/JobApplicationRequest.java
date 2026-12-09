package com.erp.hrm.recruitment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record JobApplicationRequest(

        @NotNull(message = "Candidate ID is required")
        UUID candidateId,

        @NotNull(message = "Vacancy ID is required")
        UUID vacancyId,

        @DecimalMin(value = "0.00", message = "Expected salary cannot be negative")
        BigDecimal expectedSalary,

        @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
        String notes

) {
}