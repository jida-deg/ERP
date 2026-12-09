package com.erp.hrm.employment.dto;

import com.erp.hrm.employment.entity.ContractStatus;
import com.erp.hrm.employment.entity.ContractType;
import com.erp.hrm.employment.entity.EmploymentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record EmploymentContractResponse(

        UUID id,

        UUID employeeId,

        String employeeCode,

        String employeeName,

        String contractNumber,

        ContractType contractType,

        EmploymentType employmentType,

        LocalDate startDate,

        LocalDate endDate,

        LocalDate probationStartDate,

        LocalDate probationEndDate,

        BigDecimal basicSalary,

        String currency,

        ContractStatus status,

        String jobDescription,

        String termsAndConditions,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}