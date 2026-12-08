package com.erp.hrm.recruitment.dto;

import com.erp.hrm.recruitment.entity.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record InterviewRequest(

        @NotNull(message = "Application ID is required")
        UUID applicationId,

        @NotNull(message = "Interview date is required")
        @Future(message = "Interview date must be in the future")
        LocalDateTime interviewDate,

        @NotNull(message = "Interview type is required")
        InterviewType interviewType,

        @Size(max = 255)
        String location,

        @NotNull(message = "Interviewer ID is required")
        UUID interviewerId

) {
}