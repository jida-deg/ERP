package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.CalculationType;
import com.erp.hrm.payroll.entity.ComponentType;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollItemResponse(

        UUID id,

        UUID payrollRecordId,

        UUID salaryComponentId,

        String componentName,

        ComponentType componentType,

        CalculationType calculationType,

        BigDecimal baseAmount,

        BigDecimal rate,

        BigDecimal amount,

        Boolean taxable

) {}