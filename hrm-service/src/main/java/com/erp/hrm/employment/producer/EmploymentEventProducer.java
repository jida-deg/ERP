package com.erp.hrm.employment.producer;

import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.kafka.event.employment.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmploymentEventProducer {

    private final KafkaEventPublisher eventPublisher;

    private static final String CONTRACT_CREATED =
            "hrm.employment.contract-created";

    private static final String CONTRACT_ACTIVATED =
            "hrm.employment.contract-activated";

    private static final String CONTRACT_TERMINATED =
            "hrm.employment.contract-terminated";

    private static final String CONTRACT_RENEWED =
            "hrm.employment.contract-renewed";

    private static final String STATUS_CHANGED =
            "hrm.employment.status-changed";

    public void publishContractCreated(
            EmploymentContractCreatedEvent event
    ) {
        eventPublisher.publish(
                CONTRACT_CREATED,
                event.contractId().toString(),
                event
        );

        log.info("Published employment contract created event: {}",
                event.contractId());
    }

    public void publishContractActivated(
            EmploymentContractActivatedEvent event
    ) {
        eventPublisher.publish(
                CONTRACT_ACTIVATED,
                event.contractId().toString(),
                event
        );

        log.info("Published employment contract activated event: {}",
                event.contractId());
    }

    public void publishContractTerminated(
            EmploymentContractTerminatedEvent event
    ) {
        eventPublisher.publish(
                CONTRACT_TERMINATED,
                event.contractId().toString(),
                event
        );

        log.info("Published employment contract terminated event: {}",
                event.contractId());
    }

    public void publishContractRenewed(
            EmploymentContractRenewedEvent event
    ) {
        eventPublisher.publish(
                CONTRACT_RENEWED,
                event.contractId().toString(),
                event
        );

        log.info("Published employment contract renewed event: {}",
                event.contractId());
    }

    public void publishStatusChanged(
            EmploymentStatusChangedEvent event
    ) {
        eventPublisher.publish(
                STATUS_CHANGED,
                event.contractId().toString(),
                event
        );

        log.info("Published employment status changed event: {}",
                event.contractId());
    }
@Component
@RequiredArgsConstructor
public class EmploymentEventProducer {

    private final KafkaEventPublisher eventPublisher;

    public void publishContractCreated(EmploymentContractCreatedEvent event) {
        eventPublisher.publish(
                "hrm.employment.contract-created",
                event.contractId().toString(),
                event
        );
    }

    public void publishStatusChanged(EmploymentStatusChangedEvent event) {
        eventPublisher.publish(
                "hrm.employment.status-changed",
                event.contractId().toString(),
                event
        );
    }
}    
}