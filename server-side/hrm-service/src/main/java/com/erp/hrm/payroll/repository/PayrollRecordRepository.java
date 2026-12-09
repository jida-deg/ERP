package com.erp.hrm.payroll.repository;

import com.erp.hrm.payroll.entity.PayrollRecord;
import com.erp.hrm.payroll.entity.PayrollStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayrollRecordRepository
        extends JpaRepository<PayrollRecord, UUID>,
                JpaSpecificationExecutor<PayrollRecord> {

    List<PayrollRecord> findByPayrollPeriodId(UUID payrollPeriodId);

    List<PayrollRecord> findByEmployeeId(UUID employeeId);

    Optional<PayrollRecord> findByPayrollPeriodIdAndEmployeeId(
            UUID payrollPeriodId,
            UUID employeeId
    );

    List<PayrollRecord> findByPayrollPeriodIdAndStatus(
            UUID payrollPeriodId,
            PayrollStatus status
    );

    boolean existsByPayrollPeriodIdAndEmployeeId(
            UUID payrollPeriodId,
            UUID employeeId
    );

    long countByPayrollPeriodIdAndStatus(
            UUID payrollPeriodId,
            PayrollStatus status
    );
}