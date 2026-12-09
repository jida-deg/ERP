package com.erp.hrm.attendance.mapper;

import com.erp.hrm.attendance.dto.AttendanceResponse;
import com.erp.hrm.attendance.entity.Attendance;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    public AttendanceResponse toResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getEmployeeCode(),
                attendance.getAttendanceDate(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getCheckInRemarks(),
                attendance.getCheckOutRemarks(),
                attendance.getWorkingHours(),
                attendance.getOvertimeHours(),
                attendance.getStatus(),
                attendance.getCreatedAt(),
                attendance.getUpdatedAt()
        );
    }
}