package com.erp.hrm.position.dto;

import com.erp.hrm.position.entity.PositionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PositionResponse(

        UUID id,

        String positionCode,

        String title,

        String description,

        UUID departmentId,

        String departmentName,

        PositionStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}