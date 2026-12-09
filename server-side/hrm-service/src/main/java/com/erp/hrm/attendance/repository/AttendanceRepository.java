package com.erp.hrm.attendance.repository;

import com.erp.hrm.attendance.entity.Attendance;
import com.erp.hrm.attendance.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository
        extends JpaRepository<Attendance, UUID>,
                JpaSpecificationExecutor<Attendance> {

    // Find attendance for an employee on a specific date
    Optional<Attendance> findByEmployeeIdAndAttendanceDate(
            UUID employeeId,
            LocalDate attendanceDate
    );

    // Check whether an employee already has attendance for a date
    boolean existsByEmployeeIdAndAttendanceDate(
            UUID employeeId,
            LocalDate attendanceDate
    );

    // Get attendance history for an employee
    List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(
            UUID employeeId
    );

    Page<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(
            UUID employeeId,
            Pageable pageable
    );

    // Find attendance records by date
    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    // Find attendance records by status
    List<Attendance> findByStatus(AttendanceStatus status);

    // Find attendance records within a date range
    List<Attendance> findByAttendanceDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}