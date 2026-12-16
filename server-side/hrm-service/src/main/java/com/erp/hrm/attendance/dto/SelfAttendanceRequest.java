package com.erp.hrm.attendance.dto;

import jakarta.validation.constraints.Size;

public record SelfAttendanceRequest(
        @Size(max = 500)
        String remarks
) {
}
