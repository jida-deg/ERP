package com.erp.hrm.position.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record PositionRequest(

        @NotBlank(message = "Position code is required")
        @Size(max = 30, message = "Position code must not exceed 30 characters")
        String positionCode,

        @NotBlank(message = "Position title is required")
        @Size(max = 100, message = "Position title must not exceed 100 characters")
        String title,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,

        @NotNull(message = "Department ID is required")
        UUID departmentId

) {
}