package com.erp.hrm.recruitment.dto;

import com.erp.hrm.recruitment.entity.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record JobApplicationResponse(

        UUID id,
        UUID candidateId,
        String candidateName,
        String candidateEmail,
        UUID vacancyId,
        String vacancyTitle,
        String vacancyCode,
        LocalDate applicationDate,
        ApplicationStatus status,
        BigDecimal expectedSalary,
        String notes,
        UUID reviewedBy,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}