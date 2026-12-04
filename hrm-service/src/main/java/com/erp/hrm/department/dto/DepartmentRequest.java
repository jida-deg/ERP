package com.erp.hrm.department.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record DepartmentRequest(

        @NotBlank(message = "Department code is required")
        @Size(max = 30, message = "Department code cannot exceed 30 characters")
        String departmentCode,

        @NotBlank(message = "Department name is required")
        @Size(max = 100, message = "Department name cannot exceed 100 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        UUID parentDepartmentId

) {
}