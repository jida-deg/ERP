package com.erp.hrm.employment.dto;

import com.erp.hrm.employment.entity.ContractType;
import com.erp.hrm.employment.entity.EmploymentType;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record EmploymentContractRequest(

        @NotNull
        UUID employeeId,

        @NotBlank
        @Size(max = 50)
        String contractNumber,

        @NotNull
        ContractType contractType,

        @NotNull
        EmploymentType employmentType,

        @NotNull
        LocalDate startDate,

        LocalDate endDate,

        LocalDate probationStartDate,

        LocalDate probationEndDate,

        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal basicSalary,

        @NotBlank
        @Size(min = 3, max = 3)
        String currency,

        @Size(max = 10000)
        String jobDescription,

        @Size(max = 10000)
        String termsAndConditions

) {}