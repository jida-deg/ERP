package com.erp.hrm.leave.producer;

import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.kafka.event.leave.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LeaveEventProducer {

    private final KafkaEventPublisher eventPublisher;

    private static final String LEAVE_REQUESTED =
            "hrm.leave.requested";

    private static final String LEAVE_APPROVED =
            "hrm.leave.approved";

    private static final String LEAVE_REJECTED =
            "hrm.leave.rejected";

    private static final String LEAVE_CANCELLED =
            "hrm.leave.cancelled";

    public void publishLeaveRequested(LeaveRequestedEvent event) {
        eventPublisher.publish(LEAVE_REQUESTED, event.leaveRequestId(), event);
        log.info("Published leave requested event: {}", event.leaveRequestId());
    }

    public void publishLeaveApproved(LeaveApprovedEvent event) {
        eventPublisher.publish(LEAVE_APPROVED, event.leaveRequestId(), event);
        log.info("Published leave approved event: {}", event.leaveRequestId());
    }

    public void publishLeaveRejected(LeaveRejectedEvent event) {
        eventPublisher.publish(LEAVE_REJECTED, event.leaveRequestId(), event);
        log.info("Published leave rejected event: {}", event.leaveRequestId());
    }

    public void publishLeaveCancelled(LeaveCancelledEvent event) {
        eventPublisher.publish(LEAVE_CANCELLED, event.leaveRequestId(), event);
        log.info("Published leave cancelled event: {}", event.leaveRequestId());
    }
}