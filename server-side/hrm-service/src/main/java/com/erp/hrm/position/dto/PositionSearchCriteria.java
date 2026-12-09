package com.erp.hrm.position.dto;

import com.erp.hrm.position.entity.PositionStatus;

import java.util.UUID;

public record PositionSearchCriteria(

        String positionCode,

        String title,

        UUID departmentId,

        PositionStatus status

) {
}