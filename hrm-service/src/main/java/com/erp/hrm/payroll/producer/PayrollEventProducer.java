package com.erp.hrm.payroll.producer;

import com.erp.hrm.kafka.event.payroll.PayrollApprovedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PayrollEventProducer {

    private static final String PAYROLL_APPROVED_TOPIC =
            "hrm.payroll.approved";

    private final KafkaEventPublisher eventPublisher;

    public void publishPayrollApproved(
            PayrollApprovedEvent event
    ) {

        eventPublisher.publish(
                PAYROLL_APPROVED_TOPIC,
                event.payrollPeriodId(),
                event
        );
    }
}