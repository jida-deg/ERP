package com.erp.hrm.payroll.service;

import com.erp.hrm.payroll.dto.PayrollItemRequest;
import com.erp.hrm.payroll.dto.PayrollItemResponse;

import java.util.List;
import java.util.UUID;

public interface PayrollItemService {

    PayrollItemResponse createPayrollItem(PayrollItemRequest request);

    PayrollItemResponse getPayrollItemById(UUID itemId);

    List<PayrollItemResponse> getPayrollItemsByPayrollRecord(
            UUID payrollRecordId
    );

    void deletePayrollItem(UUID itemId);
}