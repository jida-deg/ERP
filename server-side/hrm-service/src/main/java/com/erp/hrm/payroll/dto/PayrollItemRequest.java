package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.CalculationType;
import com.erp.hrm.payroll.entity.ComponentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollItemRequest(

        @NotNull
        UUID payrollRecordId,

        UUID salaryComponentId,

        @NotBlank
        @Size(max = 100)
        String componentName,

        @NotNull
        ComponentType componentType,

        @NotNull
        CalculationType calculationType,

        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal baseAmount,

        @DecimalMin("0.00")
        @Digits(integer = 6, fraction = 2)
        BigDecimal rate,

        @NotNull
        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @NotNull
        Boolean taxable

) {}