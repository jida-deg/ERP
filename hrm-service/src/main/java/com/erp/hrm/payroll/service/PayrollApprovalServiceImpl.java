package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.kafka.event.payroll.PayrollApprovedEvent;
import com.erp.hrm.payroll.entity.PayrollPeriod;
import com.erp.hrm.payroll.entity.PayrollPeriodStatus;
import com.erp.hrm.payroll.producer.PayrollEventProducer;
import com.erp.hrm.payroll.repository.PayrollPeriodRepository;
import com.erp.hrm.payroll.repository.PayrollRecordRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import com.erp.hrm.payroll.entity.PayrollRecord;
// import java.math.BigDecimal;
import java.util.List;
// import com.erp.hrm.payroll.repository.PayrollRecordRepository;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollApprovalServiceImpl implements PayrollApprovalService {

    private final PayrollPeriodRepository payrollPeriodRepository;
    private final PayrollEventProducer payrollEventProducer;
    private final PayrollRecordRepository payrollRecordRepository;

    @Override
    @Transactional
    public void approvePayroll(UUID payrollPeriodId, UUID approvedBy) {

        PayrollPeriod period = payrollPeriodRepository.findById(payrollPeriodId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payroll period not found: " + payrollPeriodId
                        )
                );

        if (period.getStatus() != PayrollPeriodStatus.PROCESSED) {
            throw new IllegalStateException(
                    "Only processed payroll periods can be approved."
            );
        }

        period.setStatus(PayrollPeriodStatus.APPROVED);
        period.setApprovedBy(approvedBy);
        period.setApprovedAt(LocalDateTime.now());

     List<PayrollRecord> records =
        payrollRecordRepository.findByPayrollPeriodId(period.getId());

if (records.isEmpty()) {
    throw new IllegalStateException(
            "Cannot approve payroll without payroll records."
    );
}

Map<String, List<PayrollRecord>> recordsByCurrency =
        records.stream().collect(
                Collectors.groupingBy(record -> record.getCurrency())
        );

List<PayrollApprovedEvent.PayrollCurrencySummary> totals =
        recordsByCurrency.entrySet().stream()
                .map(entry -> {
                    List<PayrollRecord> currencyRecords = entry.getValue();

                    BigDecimal earnings = currencyRecords.stream()
                            .map(record -> record.getTotalEarnings())
                            .reduce(BigDecimal.ZERO, (total, amount) -> total.add(amount));

                    BigDecimal deductions = currencyRecords.stream()
                            .map(record -> record.getTotalDeductions())
                            .reduce(BigDecimal.ZERO, (total, amount) -> total.add(amount));

                    BigDecimal netSalary = currencyRecords.stream()
                            .map(record -> record.getNetSalary())
                            .reduce(BigDecimal.ZERO, (total, amount) -> total.add(amount));

                    return new PayrollApprovedEvent.PayrollCurrencySummary(
                            entry.getKey(),
                            earnings,
                            deductions,
                            netSalary
                    );
                })
                .toList();

PayrollApprovedEvent event = new PayrollApprovedEvent(
        UUID.randomUUID(),
        "PAYROLL_APPROVED",
        period.getId(),
        period.getPeriodName(),
        period.getStartDate(),
        period.getEndDate(),
        records.size(),
        totals,
        approvedBy,
        LocalDateTime.now()
);

        // Publish only after the database transaction commits.
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        payrollEventProducer.publishPayrollApproved(event);
                    }
                }
        );
    }
}