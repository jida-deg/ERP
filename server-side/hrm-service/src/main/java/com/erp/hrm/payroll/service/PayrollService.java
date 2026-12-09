package com.erp.hrm.payroll.service;

import com.erp.hrm.payroll.dto.*;

import java.util.List;
import java.util.UUID;

public interface PayrollService {

    // Salary structures
    SalaryStructureResponse createSalaryStructure(
            SalaryStructureRequest request
    );

    SalaryStructureResponse updateSalaryStructure(
            UUID id,
            SalaryStructureRequest request
    );

    SalaryStructureResponse getSalaryStructureById(UUID id);

    List<SalaryStructureResponse> getAllSalaryStructures();

    // Salary components
    SalaryComponentResponse createSalaryComponent(
            SalaryComponentRequest request
    );

    SalaryComponentResponse updateSalaryComponent(
            UUID id,
            SalaryComponentRequest request
    );

    List<SalaryComponentResponse> getSalaryComponents(
            UUID salaryStructureId
    );

    // Payroll periods
    PayrollPeriodResponse createPayrollPeriod(
            PayrollPeriodRequest request
    );

    PayrollPeriodResponse getPayrollPeriodById(UUID id);

    List<PayrollPeriodResponse> getAllPayrollPeriods();

    // Payroll records
    List<PayrollRecordResponse> getPayrollRecords(
            PayrollSearchCriteria criteria
    );
}