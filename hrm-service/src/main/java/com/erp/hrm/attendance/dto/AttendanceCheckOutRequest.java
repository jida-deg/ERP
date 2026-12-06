package com.erp.hrm.attendance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.UUID;

public record AttendanceCheckOutRequest(
        @NotNull
        UUID employeeId,

        @NotNull
        LocalDateTime checkOutTime,

        @Size(max = 500)
        String remarks,

        @Pattern(regexp = "PRESENT|LATE|ABSENT|HALF_DAY|ON_LEAVE", message = "Invalid attendance status")
        String status
) {
}
