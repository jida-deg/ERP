package com.erp.hrm.leave.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record LeaveRequestCreateRequest(

        @NotNull
        UUID employeeId,

        @NotNull
        UUID leaveTypeId,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate,

        @NotBlank
        @Size(max = 1000)
        String reason

) {}