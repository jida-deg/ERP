package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.CalculationType;
import com.erp.hrm.payroll.entity.ComponentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record SalaryComponentRequest(

        @NotNull
        UUID salaryStructureId,

        @NotBlank
        @Size(max = 100)
        String componentName,

        @NotNull
        ComponentType componentType,

        @NotNull
        CalculationType calculationType,

        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal amount,

        @DecimalMin("0.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal percentage,

        Boolean taxable,

        Boolean active

) {}