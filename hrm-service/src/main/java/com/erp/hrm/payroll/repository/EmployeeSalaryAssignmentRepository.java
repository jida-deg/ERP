package com.erp.hrm.payroll.repository;


import com.erp.hrm.payroll.entity.EmployeeSalaryAssignment;
import com.erp.hrm.payroll.entity.SalaryAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeSalaryAssignmentRepository
        extends JpaRepository<EmployeeSalaryAssignment, UUID> {

    List<EmployeeSalaryAssignment> findByEmployeeIdOrderByEffectiveFromDesc(
            UUID employeeId
    );

    List<EmployeeSalaryAssignment> findByEmployeeIdAndStatus(
            UUID employeeId,
            SalaryAssignmentStatus status
    );

    Optional<EmployeeSalaryAssignment>
    findFirstByEmployeeIdAndStatusAndEffectiveFromLessThanEqualAndEffectiveToIsNullOrderByEffectiveFromDesc(
            UUID employeeId,
            SalaryAssignmentStatus status,
            LocalDate date
    );

    Optional<EmployeeSalaryAssignment>
    findFirstByEmployeeIdAndStatusAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqualOrderByEffectiveFromDesc(
            UUID employeeId,
            SalaryAssignmentStatus status,
            LocalDate effectiveFrom,
            LocalDate effectiveTo
    );

    boolean existsByEmployeeIdAndStatusAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(
            UUID employeeId,
            SalaryAssignmentStatus status,
            LocalDate effectiveTo,
            LocalDate effectiveFrom
    );

    List<EmployeeSalaryAssignment>
    findByEmployeeIdAndEffectiveFromLessThanEqualAndEffectiveToGreaterThanEqual(
            UUID employeeId,
            LocalDate date,
            LocalDate date2
    );

    @Query("""
    SELECT a
    FROM EmployeeSalaryAssignment a
    WHERE a.employee.id = :employeeId
      AND a.status = :status
      AND a.effectiveFrom <= :date
      AND (a.effectiveTo IS NULL OR a.effectiveTo >= :date)
    ORDER BY a.effectiveFrom DESC
""")
List<EmployeeSalaryAssignment> findEffectiveAssignments(
        @Param("employeeId") UUID employeeId,
        @Param("status") SalaryAssignmentStatus status,
        @Param("date") LocalDate date
);
}