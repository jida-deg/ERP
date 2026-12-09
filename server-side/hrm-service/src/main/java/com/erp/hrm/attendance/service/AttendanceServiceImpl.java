package com.erp.hrm.attendance.service;

import com.erp.hrm.attendance.dto.AttendanceCheckInRequest;
import com.erp.hrm.attendance.dto.AttendanceCheckOutRequest;
import com.erp.hrm.attendance.dto.AttendanceResponse;
import com.erp.hrm.attendance.dto.AttendanceSearchCriteria;
import com.erp.hrm.attendance.entity.Attendance;
import com.erp.hrm.attendance.entity.AttendanceStatus;
import com.erp.hrm.attendance.mapper.AttendanceMapper;
import com.erp.hrm.attendance.repository.AttendanceRepository;
import com.erp.hrm.attendance.specification.AttendanceSpecification;
import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final AttendanceMapper attendanceMapper;
    private final EmployeeRepository employeeRepository;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            AttendanceMapper attendanceMapper,
            EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.attendanceMapper = attendanceMapper;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public AttendanceResponse checkIn(AttendanceCheckInRequest request) {
        Employee employee = findEmployee(request.employeeId());
        LocalDate attendanceDate = request.checkInTime().toLocalDate();
        ensureNoAttendance(employee.getId(), attendanceDate);

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(attendanceDate);
        attendance.setCheckIn(request.checkInTime());
        attendance.setCheckInRemarks(request.remarks());
        if (request.status() != null) {
            attendance.setStatus(AttendanceStatus.valueOf(request.status()));
        }

        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    @Override
    public AttendanceResponse checkOut(AttendanceCheckOutRequest request) {
        LocalDate attendanceDate = request.checkOutTime().toLocalDate();
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(
                        request.employeeId(),
                        attendanceDate
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found for employee " + request.employeeId()
                                + " on " + attendanceDate
                ));

        if (attendance.getCheckIn() == null) {
            throw new DuplicateResourceException(
                    "Attendance has no check-in time for employee "
                            + request.employeeId() + " on " + attendanceDate
            );
        }
        if (attendance.getCheckOut() != null) {
            throw new DuplicateResourceException(
                    "Attendance is already checked out for employee "
                            + request.employeeId() + " on " + attendanceDate
            );
        }

        attendance.setCheckOut(request.checkOutTime());
        attendance.setCheckOutRemarks(request.remarks());
        attendance.setWorkingHours(calculateWorkingHours(
                attendance.getCheckIn(),
                request.checkOutTime()
        ));
        if (request.status() != null) {
            attendance.setStatus(AttendanceStatus.valueOf(request.status()));
        }

        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponse> getAllAttendance(
            AttendanceSearchCriteria criteria,
            Pageable pageable) {
        return attendanceRepository.findAll(
                        AttendanceSpecification.withFilters(criteria),
                        pageable
                )
                .map(attendanceMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponse> getEmployeeAttendance(
            UUID employeeId,
            Pageable pageable) {
        return attendanceRepository
                .findByEmployeeIdOrderByAttendanceDateDesc(employeeId, pageable)
                .map(attendanceMapper::toResponse);
    }

    @Override
    public AttendanceResponse createAttendance(Attendance attendance) {
        ensureNoAttendance(
                attendance.getEmployee().getId(),
                attendance.getAttendanceDate()
        );
        Attendance savedAttendance = attendanceRepository.save(attendance);
        return attendanceMapper.toResponse(savedAttendance);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AttendanceResponse> getAttendanceById(UUID id) {
        return attendanceRepository.findById(id)
                .map(attendanceMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAllAttendances() {
        return attendanceRepository.findAll().stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendancesByEmployeeId(UUID employeeId) {
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendancesByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendancesByStatus(AttendanceStatus status) {
        return attendanceRepository.findByStatus(status).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendancesByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByAttendanceDateBetween(startDate, endDate).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }

    private Employee findEmployee(UUID employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + employeeId
                ));
    }

    private void ensureNoAttendance(UUID employeeId, LocalDate attendanceDate) {
        if (attendanceRepository.existsByEmployeeIdAndAttendanceDate(
                employeeId,
                attendanceDate
        )) {
            throw new DuplicateResourceException(
                    "Attendance record already exists for employee "
                            + employeeId + " on " + attendanceDate
            );
        }
    }

    private BigDecimal calculateWorkingHours(
            LocalDateTime checkIn,
            LocalDateTime checkOut) {
        long seconds = Duration.between(checkIn, checkOut).getSeconds();
        return BigDecimal.valueOf(seconds)
                .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP);
    }
}