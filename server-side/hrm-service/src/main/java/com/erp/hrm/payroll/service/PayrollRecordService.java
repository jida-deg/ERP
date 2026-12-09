package com.erp.hrm.payroll.service;

import com.erp.hrm.payroll.dto.PayrollRecordResponse;
import com.erp.hrm.payroll.entity.PayrollStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PayrollRecordService {

    PayrollRecordResponse getRecordById(UUID recordId);

    Page<PayrollRecordResponse> getAllRecords(
            UUID employeeId,
            UUID payrollPeriodId,
            PayrollStatus status,
            String currency,
            Pageable pageable
    );

    Page<PayrollRecordResponse> getEmployeeRecords(
            UUID employeeId,
            Pageable pageable
    );

    Page<PayrollRecordResponse> getPeriodRecords(
            UUID payrollPeriodId,
            Pageable pageable
    );
}