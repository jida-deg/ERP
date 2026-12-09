package com.erp.hrm.payroll.mapper;

import com.erp.hrm.payroll.dto.*;
import com.erp.hrm.payroll.entity.*;
import org.springframework.stereotype.Component;
// import java.util.UUID;

@Component
public class PayrollMapper {

    // ==========================================
    // SALARY STRUCTURE
    // ==========================================

    public SalaryStructure toSalaryStructureEntity(
            SalaryStructureRequest request
    ) {
        return SalaryStructure.builder()
                .name(request.name())
                .description(request.description())
                .currency(request.currency())
                .active(request.active() != null
                        ? request.active()
                        : true)
                .build();
    }

    public void updateSalaryStructure(
            SalaryStructure structure,
            SalaryStructureRequest request
    ) {
        structure.setName(request.name());
        structure.setDescription(request.description());
        structure.setCurrency(request.currency());

        if (request.active() != null) {
            structure.setActive(request.active());
        }
    }

    public SalaryStructureResponse toSalaryStructureResponse(
            SalaryStructure structure
    ) {
        return new SalaryStructureResponse(
                structure.getId(),
                structure.getName(),
                structure.getDescription(),
                structure.getCurrency(),
                structure.getActive(),
                structure.getCreatedAt(),
                structure.getUpdatedAt()
        );
    }

    // ==========================================
    // SALARY COMPONENT
    // ==========================================

    public SalaryComponent toSalaryComponentEntity(
            SalaryComponentRequest request,
            SalaryStructure structure
    ) {
        return SalaryComponent.builder()
                .salaryStructure(structure)
                .componentName(request.componentName())
                .componentType(request.componentType())
                .calculationType(request.calculationType())
                .amount(request.amount())
                .percentage(request.percentage())
                .taxable(request.taxable() != null
                        ? request.taxable()
                        : true)
                .active(request.active() != null
                        ? request.active()
                        : true)
                .build();
    }

    public void updateSalaryComponent(
            SalaryComponent component,
            SalaryComponentRequest request
    ) {
        component.setComponentName(request.componentName());
        component.setComponentType(request.componentType());
        component.setCalculationType(request.calculationType());
        component.setAmount(request.amount());
        component.setPercentage(request.percentage());

        if (request.taxable() != null) {
            component.setTaxable(request.taxable());
        }

        if (request.active() != null) {
            component.setActive(request.active());
        }
    }

    public SalaryComponentResponse toSalaryComponentResponse(
            SalaryComponent component
    ) {
        return new SalaryComponentResponse(
                component.getId(),
                component.getSalaryStructure().getId(),
                component.getSalaryStructure().getName(),
                component.getComponentName(),
                component.getComponentType(),
                component.getCalculationType(),
                component.getAmount(),
                component.getPercentage(),
                component.getTaxable(),
                component.getActive()
        );
    }

    // ==========================================
    // PAYROLL PERIOD
    // ==========================================

    public PayrollPeriod toPayrollPeriodEntity(
            PayrollPeriodRequest request
    ) {
        return PayrollPeriod.builder()
                .periodName(request.periodName())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .status(PayrollPeriodStatus.OPEN)
                .build();
    }

    public PayrollPeriodResponse toPayrollPeriodResponse(
            PayrollPeriod period
    ) {
        return new PayrollPeriodResponse(
                period.getId(),
                period.getPeriodName(),
                period.getStartDate(),
                period.getEndDate(),
                period.getStatus(),
                period.getProcessedAt(),
                period.getApprovedAt(),
                period.getApprovedBy(),
                period.getCreatedAt(),
                period.getUpdatedAt()
        );
    }

    // ==========================================
    // PAYROLL RECORD
    // ==========================================

    public PayrollRecordResponse toPayrollRecordResponse(
            PayrollRecord record
    ) {
        String employeeName =
                record.getEmployee().getFirstName()
                + " "
                + record.getEmployee().getLastName();

        return new PayrollRecordResponse(
                record.getId(),
                record.getPayrollPeriod().getId(),
                record.getPayrollPeriod().getPeriodName(),
                record.getEmployee().getId(),
                record.getEmployee().getEmployeeCode(),
                employeeName,
                record.getBasicSalary(),
                record.getTotalEarnings(),
                record.getTotalDeductions(),
                record.getNetSalary(),
                record.getCurrency(),
                record.getStatus(),
                record.getProcessedAt(),
                record.getCreatedAt()
        );
    }
}