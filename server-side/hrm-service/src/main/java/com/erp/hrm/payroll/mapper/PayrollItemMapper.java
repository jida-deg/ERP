package com.erp.hrm.payroll.mapper;

import com.erp.hrm.payroll.dto.PayrollItemRequest;
import com.erp.hrm.payroll.dto.PayrollItemResponse;
import com.erp.hrm.payroll.entity.PayrollItem;
import com.erp.hrm.payroll.entity.PayrollRecord;
import com.erp.hrm.payroll.entity.SalaryComponent;
import org.springframework.stereotype.Component;

@Component
public class PayrollItemMapper {

    public PayrollItem toEntity(
            PayrollItemRequest request,
            PayrollRecord payrollRecord,
            SalaryComponent salaryComponent
    ) {
        return PayrollItem.builder()
                .payrollRecord(payrollRecord)
                .salaryComponent(salaryComponent)
                .componentName(request.componentName())
                .componentType(request.componentType())
                .calculationType(request.calculationType())
                .baseAmount(request.baseAmount())
                .rate(request.rate())
                .amount(request.amount())
                .taxable(request.taxable())
                .build();
    }

    public PayrollItemResponse toResponse(PayrollItem item) {
        return new PayrollItemResponse(
                item.getId(),
                item.getPayrollRecord().getId(),
                item.getSalaryComponent() != null
                        ? item.getSalaryComponent().getId()
                        : null,
                item.getComponentName(),
                item.getComponentType(),
                item.getCalculationType(),
                item.getBaseAmount(),
                item.getRate(),
                item.getAmount(),
                item.getTaxable()
        );
    }
}