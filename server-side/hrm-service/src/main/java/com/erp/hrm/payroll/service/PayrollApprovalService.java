package com.erp.hrm.payroll.service;

import java.util.UUID;

public interface PayrollApprovalService {

    void approvePayroll(
            UUID payrollPeriodId,
            UUID approvedBy
    );
}