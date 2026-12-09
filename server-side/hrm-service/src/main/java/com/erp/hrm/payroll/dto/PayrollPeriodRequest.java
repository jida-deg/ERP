package com.erp.hrm.payroll.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PayrollPeriodRequest(

        @NotBlank
        @Size(max = 100)
        String periodName,

        @NotNull
        LocalDate startDate,

        @NotNull
        LocalDate endDate

) {}