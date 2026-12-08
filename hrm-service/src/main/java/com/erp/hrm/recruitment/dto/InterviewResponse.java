package com.erp.hrm.recruitment.dto;

import com.erp.hrm.recruitment.entity.InterviewStatus;
import com.erp.hrm.recruitment.entity.InterviewType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InterviewResponse(

        UUID id,
        UUID applicationId,
        String candidateName,
        String vacancyTitle,
        LocalDateTime interviewDate,
        InterviewType interviewType,
        String location,
        UUID interviewerId,
        InterviewStatus status,
        BigDecimal score,
        String feedback,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}