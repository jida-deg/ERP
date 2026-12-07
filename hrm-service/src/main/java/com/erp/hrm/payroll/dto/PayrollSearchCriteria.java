package com.erp.hrm.payroll.dto;

import com.erp.hrm.payroll.entity.PayrollStatus;

import java.util.UUID;

public record PayrollSearchCriteria(

        UUID employeeId,

        UUID payrollPeriodId,

        PayrollStatus status

) {}