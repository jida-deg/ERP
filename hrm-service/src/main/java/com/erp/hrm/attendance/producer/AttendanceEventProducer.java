package com.erp.hrm.attendance.producer;

import com.erp.hrm.attendance.entity.Attendance;
import com.erp.hrm.kafka.event.attendance.AttendanceCheckedInEvent;
import com.erp.hrm.kafka.event.attendance.AttendanceCheckedOutEvent;
import com.erp.hrm.kafka.event.attendance.AttendanceRecordedEvent;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AttendanceEventProducer {

    private final KafkaEventPublisher eventPublisher;

    public void publishCheckIn(Attendance attendance) {

        var event = new AttendanceCheckedInEvent(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getCheckIn(),
                java.time.LocalDateTime.now()
        );

        eventPublisher.publish(
                "hrm.attendance.checked-in",
                attendance.getEmployee().getId(),
                event
        );
    }

    public void publishCheckOut(Attendance attendance) {

        var event = new AttendanceCheckedOutEvent(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getWorkingHours(),
                attendance.getOvertimeHours(),
                java.time.LocalDateTime.now()
        );

        eventPublisher.publish(
                "hrm.attendance.checked-out",
                attendance.getEmployee().getId(),
                event
        );
    }

    public void publishAttendanceRecorded(Attendance attendance) {

        var event = new AttendanceRecordedEvent(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getAttendanceDate(),
                attendance.getStatus()
        );

        eventPublisher.publish(
                "hrm.attendance.recorded",
                attendance.getEmployee().getId(),
                event
        );
    }
}