package com.erp.hrm.payroll.mapper;

import com.erp.hrm.payroll.dto.PayrollRecordResponse;
import com.erp.hrm.payroll.entity.PayrollRecord;
import org.springframework.stereotype.Component;

@Component
public class PayrollRecordMapper {

    public PayrollRecordResponse toResponse(PayrollRecord record) {

        return new PayrollRecordResponse(
                record.getId(),
                record.getPayrollPeriod().getId(),
                record.getPayrollPeriod().getPeriodName(),
                record.getEmployee().getId(),
                record.getEmployee().getEmployeeCode(),
                record.getEmployee().getFirstName() + " "
                        + record.getEmployee().getLastName(),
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