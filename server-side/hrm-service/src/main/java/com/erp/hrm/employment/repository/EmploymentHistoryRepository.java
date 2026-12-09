package com.erp.hrm.employment.repository;

import com.erp.hrm.employment.entity.EmploymentHistory;
import com.erp.hrm.employment.entity.EmploymentChangeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EmploymentHistoryRepository
        extends JpaRepository<EmploymentHistory, UUID>,
                JpaSpecificationExecutor<EmploymentHistory> {

    // Get complete employment history of an employee
    List<EmploymentHistory> findByEmployeeIdOrderByEffectiveDateDesc(
            UUID employeeId
    );

    // Find history by employee and change type
    List<EmploymentHistory> findByEmployeeIdAndChangeType(
            UUID employeeId,
            EmploymentChangeType changeType
    );

    // Find history by contract
    List<EmploymentHistory> findByContractId(UUID contractId);

    // Find history within a date range
    List<EmploymentHistory> findByEffectiveDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Find history by employee within a date range
    List<EmploymentHistory> findByEmployeeIdAndEffectiveDateBetween(
            UUID employeeId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Get history by change type
    List<EmploymentHistory> findByChangeType(
            EmploymentChangeType changeType
    );
}