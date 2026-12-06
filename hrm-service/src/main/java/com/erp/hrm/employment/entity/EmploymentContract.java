package com.erp.hrm.employment.entity;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.util.BaseEntity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
// import jakarta.validation.constraints.Size;

 

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "employment_contracts",
    indexes = {
        @Index(name = "idx_employment_contract_employee", columnList = "employee_id"),
        @Index(name = "idx_employment_contract_status", columnList = "status"),
        @Index(name = "idx_employment_contract_dates", columnList = "start_date,end_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmploymentContract extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "contract_number", nullable = false, unique = true, length = 50)
    private String contractNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, length = 30)
    private ContractType contractType;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 30)
    private EmploymentType employmentType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "probation_start_date")
    private LocalDate probationStartDate;

    @Column(name = "probation_end_date")
    private LocalDate probationEndDate;

    @DecimalMin(value = "0.00")
    @Column(name = "basic_salary", precision = 12, scale = 2)
    private BigDecimal basicSalary;

    @Builder.Default
    @Column(nullable = false, length = 3)
    private String currency = "ETB";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ContractStatus status = ContractStatus.DRAFT;

    @Column(name = "job_description", columnDefinition = "TEXT")
    private String jobDescription;

    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;
}