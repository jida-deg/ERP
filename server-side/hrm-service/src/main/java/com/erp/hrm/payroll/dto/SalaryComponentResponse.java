package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.CalculationType;
import com.erp.hrm.payroll.entity.ComponentType;

import java.math.BigDecimal;
import java.util.UUID;

public record SalaryComponentResponse(

        UUID id,
        UUID salaryStructureId,
        String salaryStructureName,
        String componentName,
        ComponentType componentType,
        CalculationType calculationType,
        BigDecimal amount,
        BigDecimal percentage,
        Boolean taxable,
        Boolean active

) {}