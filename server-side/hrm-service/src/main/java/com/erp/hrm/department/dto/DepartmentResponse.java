package com.erp.hrm.department.dto;

import com.erp.hrm.department.entity.DepartmentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DepartmentResponse(

        UUID id,

        String departmentCode,

        String name,

        String description,

        UUID parentDepartmentId,

        String parentDepartmentName,

        DepartmentStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}