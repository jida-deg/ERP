package com.erp.hrm.employment.entity;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.util.BaseEntity;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
    name = "employment_history",
    indexes = {
        @Index(name = "idx_employment_history_employee", columnList = "employee_id"),
        @Index(name = "idx_employment_history_contract", columnList = "contract_id"),
        @Index(name = "idx_employment_history_effective_date", columnList = "effective_date"),
        @Index(name = "idx_employment_history_change_type", columnList = "change_type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmploymentHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private EmploymentContract contract;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, length = 40)
    private EmploymentChangeType changeType;

    @Column(name = "previous_value")
    private String previousValue;

    @Column(name = "new_value")
    private String newValue;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "changed_by")
    private UUID changedBy;
}