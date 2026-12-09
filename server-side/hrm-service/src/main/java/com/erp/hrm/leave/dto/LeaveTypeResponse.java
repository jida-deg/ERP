package com.erp.hrm.leave.dto;

import java.util.UUID;

public record LeaveTypeResponse(
        UUID id,
        String code,
        String name,
        String description,
        Integer defaultDays,
        Boolean paid,
        Boolean active
) {}