package com.erp.hrm.payroll.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SalaryStructureResponse(

        UUID id,
        String name,
        String description,
        String currency,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}