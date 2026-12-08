package com.erp.hrm.recruitment.dto;

import com.erp.hrm.employment.entity.EmploymentType;
import com.erp.hrm.recruitment.entity.VacancyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record JobVacancyResponse(

        UUID id,
        String vacancyCode,
        String title,
        String description,
        UUID departmentId,
        UUID positionId,
        EmploymentType employmentType,
        String location,
        Integer numberOfPositions,
        BigDecimal minimumSalary,
        BigDecimal maximumSalary,
        String currency,
        LocalDate applicationDeadline,
        VacancyStatus status,
        UUID createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}