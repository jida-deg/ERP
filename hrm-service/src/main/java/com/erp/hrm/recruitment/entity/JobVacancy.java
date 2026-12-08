package com.erp.hrm.recruitment.entity;

import com.erp.hrm.util.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import com.erp.hrm.employment.entity.EmploymentType;

@Entity
@Table(
    name = "job_vacancies",
    indexes = {
        @Index(name = "idx_vacancy_status", columnList = "status"),
        @Index(name = "idx_vacancy_department", columnList = "department_id"),
        @Index(name = "idx_vacancy_deadline", columnList = "application_deadline")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobVacancy extends BaseEntity {

    @Column(name = "vacancy_code", nullable = false, unique = true, length = 50)
    private String vacancyCode;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    // References existing HRM Department and Position records.
    // IDs are stored without duplicating those entities.
    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "position_id")
    private UUID positionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 30)
    private EmploymentType employmentType;

    @Column(length = 150)
    private String location;

    @Column(name = "number_of_positions", nullable = false)
    @Builder.Default
    private Integer numberOfPositions = 1;

    @Column(name = "minimum_salary", precision = 12, scale = 2)
    private BigDecimal minimumSalary;

    @Column(name = "maximum_salary", precision = 12, scale = 2)
    private BigDecimal maximumSalary;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "ETB";

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private VacancyStatus status = VacancyStatus.DRAFT;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;
}