package com.erp.hrm.attendance.entity;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "attendance",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_employee_attendance_date",
            columnNames = {"employee_id", "attendance_date"}
        )
    },
    indexes = {
        @Index(name = "idx_attendance_employee", columnList = "employee_id"),
        @Index(name = "idx_attendance_date", columnList = "attendance_date"),
        @Index(name = "idx_attendance_status", columnList = "status")
    }
)
@Getter
@Setter
public class Attendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "employee_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_attendance_employee")
    )
    private Employee employee;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "check_in")
    private LocalDateTime checkIn;

    @Column(name = "check_out")
    private LocalDateTime checkOut;

    @Column(name = "check_in_remarks", length = 500)
    private String checkInRemarks;

    @Column(name = "check_out_remarks", length = 500)
    private String checkOutRemarks;

    @Column(name = "working_hours", precision = 5, scale = 2,
            nullable = false)
    private BigDecimal workingHours = BigDecimal.ZERO;

    @Column(name = "overtime_hours", precision = 5, scale = 2,
            nullable = false)
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private AttendanceStatus status = AttendanceStatus.PRESENT;
}