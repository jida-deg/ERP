package com.erp.hrm.leave.entity;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
    name = "leave_balances",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_employee_leave_balance",
            columnNames = {"employee_id", "leave_type_id", "year"}
        )
    }
)
@Getter
@Setter
public class LeaveBalance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_type_id", nullable = false)
    private LeaveType leaveType;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "entitled_days", precision = 5, scale = 2,
            nullable = false)
    private BigDecimal entitledDays = BigDecimal.ZERO;

    @Column(name = "used_days", precision = 5, scale = 2,
            nullable = false)
    private BigDecimal usedDays = BigDecimal.ZERO;

    @Column(name = "remaining_days", precision = 5, scale = 2,
            nullable = false)
    private BigDecimal remainingDays = BigDecimal.ZERO;
}