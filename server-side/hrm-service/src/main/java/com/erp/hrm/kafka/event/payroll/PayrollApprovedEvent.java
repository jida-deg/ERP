package com.erp.hrm.kafka.event.payroll;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PayrollApprovedEvent(

        UUID eventId,

        String eventType,

        UUID payrollPeriodId,

        String periodName,

        LocalDate startDate,

        LocalDate endDate,

        int totalEmployees,

        List<PayrollCurrencySummary> totalsByCurrency,

        UUID approvedBy,

        LocalDateTime occurredAt

) {

    public record PayrollCurrencySummary(

            String currency,

            BigDecimal totalEarnings,

            BigDecimal totalDeductions,

            BigDecimal totalNetSalary

    ) {
    }
}