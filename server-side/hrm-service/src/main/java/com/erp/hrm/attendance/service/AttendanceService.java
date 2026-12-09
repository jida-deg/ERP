package com.erp.hrm.attendance.service;

import com.erp.hrm.attendance.dto.AttendanceCheckInRequest;
import com.erp.hrm.attendance.dto.AttendanceCheckOutRequest;
import com.erp.hrm.attendance.dto.AttendanceResponse;
import com.erp.hrm.attendance.dto.AttendanceSearchCriteria;
import com.erp.hrm.attendance.entity.Attendance;
import com.erp.hrm.attendance.entity.AttendanceStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;  
import java.util.UUID;

public interface AttendanceService {
    AttendanceResponse checkIn(AttendanceCheckInRequest request);
    AttendanceResponse checkOut(AttendanceCheckOutRequest request);
    Page<AttendanceResponse> getAllAttendance(
            AttendanceSearchCriteria criteria,
            Pageable pageable
    );
    Page<AttendanceResponse> getEmployeeAttendance(
            UUID employeeId,
            Pageable pageable
    );

    AttendanceResponse createAttendance(Attendance attendance);
    Optional<AttendanceResponse> getAttendanceById(UUID id);
    List<AttendanceResponse> getAllAttendances();
    List<AttendanceResponse> getAttendancesByEmployeeId(UUID employeeId);
    List<AttendanceResponse> getAttendancesByDate(LocalDate date);
    List<AttendanceResponse> getAttendancesByStatus(AttendanceStatus status);
    List<AttendanceResponse> getAttendancesByDateRange(LocalDate startDate, LocalDate endDate);
}