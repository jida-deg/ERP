package com.erp.hrm.attendance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.erp.hrm.attendance.dto.AttendanceCheckInRequest;
import com.erp.hrm.attendance.dto.AttendanceCheckOutRequest;
import com.erp.hrm.attendance.dto.AttendanceResponse;
import com.erp.hrm.attendance.entity.Attendance;
import com.erp.hrm.attendance.entity.AttendanceStatus;
import com.erp.hrm.attendance.mapper.AttendanceMapper;
import com.erp.hrm.attendance.repository.AttendanceRepository;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AttendanceServiceImplTest {

    private final AttendanceRepository attendanceRepository =
            org.mockito.Mockito.mock(AttendanceRepository.class);
    private final AttendanceMapper attendanceMapper =
            org.mockito.Mockito.mock(AttendanceMapper.class);
    private final EmployeeRepository employeeRepository =
            org.mockito.Mockito.mock(EmployeeRepository.class);

    private AttendanceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AttendanceServiceImpl(
                attendanceRepository,
                attendanceMapper,
                employeeRepository
        );
    }

    @Test
    void checkInCreatesAttendanceForEmployeeAndSavesRemarks() {
        UUID employeeId = UUID.randomUUID();
        LocalDateTime checkInTime = LocalDateTime.of(2026, 12, 6, 9, 0);
        Employee employee = org.mockito.Mockito.mock(Employee.class);
        when(employee.getId()).thenReturn(employeeId);
        when(employeeRepository.findById(employeeId))
                .thenReturn(Optional.of(employee));
        when(attendanceRepository.existsByEmployeeIdAndAttendanceDate(
                employeeId,
                checkInTime.toLocalDate()
        )).thenReturn(false);

        AttendanceResponse expected = response(employeeId, checkInTime.toLocalDate());
        when(attendanceMapper.toResponse(any(Attendance.class)))
                .thenReturn(expected);
        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse actual = service.checkIn(new AttendanceCheckInRequest(
                employeeId,
                checkInTime,
                "Started shift",
                "PRESENT"
        ));

        ArgumentCaptor<Attendance> attendanceCaptor =
                ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceRepository).save(attendanceCaptor.capture());
        Attendance saved = attendanceCaptor.getValue();
        assertSame(expected, actual);
        assertSame(employee, saved.getEmployee());
        assertEquals(checkInTime.toLocalDate(), saved.getAttendanceDate());
        assertEquals(checkInTime, saved.getCheckIn());
        assertEquals("Started shift", saved.getCheckInRemarks());
        assertEquals(AttendanceStatus.PRESENT, saved.getStatus());
    }

    @Test
    void checkOutStoresTimestampRemarksAndCalculatedHours() {
        UUID employeeId = UUID.randomUUID();
        LocalDate attendanceDate = LocalDate.of(2026, 12, 6);
        LocalDateTime checkInTime = attendanceDate.atTime(9, 0);
        LocalDateTime checkOutTime = attendanceDate.atTime(17, 30);
        Attendance attendance = new Attendance();
        attendance.setAttendanceDate(attendanceDate);
        attendance.setCheckIn(checkInTime);
        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                employeeId,
                attendanceDate
        )).thenReturn(Optional.of(attendance));
        when(attendanceMapper.toResponse(any(Attendance.class)))
                .thenReturn(response(employeeId, attendanceDate));
        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.checkOut(new AttendanceCheckOutRequest(
                employeeId,
                checkOutTime,
                "Shift complete",
                null
        ));

        ArgumentCaptor<Attendance> attendanceCaptor =
                ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceRepository).save(attendanceCaptor.capture());
        Attendance saved = attendanceCaptor.getValue();
        assertEquals(checkOutTime, saved.getCheckOut());
        assertEquals("Shift complete", saved.getCheckOutRemarks());
        assertEquals(new BigDecimal("8.50"), saved.getWorkingHours());
    }

    private AttendanceResponse response(UUID employeeId, LocalDate attendanceDate) {
        return new AttendanceResponse(
                UUID.randomUUID(),
                employeeId,
                "EMP-001",
                attendanceDate,
                null,
                null,
                null,
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                AttendanceStatus.PRESENT,
                null,
                null
        );
    }
}
