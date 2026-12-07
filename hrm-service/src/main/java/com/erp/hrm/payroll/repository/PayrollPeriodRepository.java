package com.erp.hrm.payroll.repository;

import com.erp.hrm.payroll.entity.PayrollPeriod;
import com.erp.hrm.payroll.entity.PayrollPeriodStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PayrollPeriodRepository
        extends JpaRepository<PayrollPeriod, UUID> {

    Optional<PayrollPeriod> findByPeriodName(String periodName);

    boolean existsByPeriodName(String periodName);

    List<PayrollPeriod> findByStatus(PayrollPeriodStatus status);

    List<PayrollPeriod> findByStartDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LocalDate endDate,
            LocalDate startDate
    );
}