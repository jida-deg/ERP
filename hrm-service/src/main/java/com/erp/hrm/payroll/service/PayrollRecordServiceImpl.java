package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.payroll.dto.PayrollRecordResponse;
import com.erp.hrm.payroll.entity.PayrollStatus;
import com.erp.hrm.payroll.mapper.PayrollRecordMapper;
import com.erp.hrm.payroll.repository.PayrollRecordRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PayrollRecordServiceImpl implements PayrollRecordService {

    private final PayrollRecordRepository payrollRecordRepository;
    private final PayrollRecordMapper payrollRecordMapper;

    /**
     * Retrieve a payroll record by its ID.
     */
    @Override
    public PayrollRecordResponse getRecordById(UUID recordId) {

        return payrollRecordRepository.findById(recordId)
                .map(payrollRecordMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll record not found: " + recordId
                ));
    }

    /**
     * Retrieve payroll records with optional filters.
     */
    @Override
    public Page<PayrollRecordResponse> getAllRecords(
            UUID employeeId,
            UUID payrollPeriodId,
            PayrollStatus status,
            String currency,
            Pageable pageable
    ) {

        return payrollRecordRepository.findAll(
                PayrollSpecification.withFilters(
                        employeeId,
                        payrollPeriodId,
                        status,
                        currency
                ),
                pageable
        ).map(payrollRecordMapper::toResponse);
    }

    /**
     * Retrieve payroll records belonging to a specific employee.
     */
    @Override
    public Page<PayrollRecordResponse> getEmployeeRecords(
            UUID employeeId,
            Pageable pageable
    ) {

        return payrollRecordRepository.findAll(
                PayrollSpecification.withFilters(
                        employeeId,
                        null,
                        null,
                        null
                ),
                pageable
        ).map(payrollRecordMapper::toResponse);
    }

    /**
     * Retrieve payroll records belonging to a specific payroll period.
     */
    @Override
    public Page<PayrollRecordResponse> getPeriodRecords(
            UUID payrollPeriodId,
            Pageable pageable
    ) {

        return payrollRecordRepository.findAll(
                PayrollSpecification.withFilters(
                        null,
                        payrollPeriodId,
                        null,
                        null
                ),
                pageable
        ).map(payrollRecordMapper::toResponse);
    }
}