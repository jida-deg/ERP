package com.erp.hrm.employment.repository;

import com.erp.hrm.employment.entity.EmploymentContract;
import com.erp.hrm.employment.entity.ContractStatus;
import com.erp.hrm.employment.entity.ContractType;
import com.erp.hrm.employment.entity.EmploymentType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmploymentContractRepository
        extends JpaRepository<EmploymentContract, UUID>,
                JpaSpecificationExecutor<EmploymentContract> {

    // Find contract by contract number
    Optional<EmploymentContract> findByContractNumber(String contractNumber);

    // Check duplicate contract number
    boolean existsByContractNumber(String contractNumber);

    // Get all contracts belonging to an employee
    List<EmploymentContract> findByEmployeeId(UUID employeeId);

    // Get contracts by employee and status
    List<EmploymentContract> findByEmployeeIdAndStatus(
            UUID employeeId,
            ContractStatus status
    );

    // Get contracts by status
    List<EmploymentContract> findByStatus(ContractStatus status);

    // Get contracts by contract type
    List<EmploymentContract> findByContractType(ContractType contractType);

    // Get contracts by employment type
    List<EmploymentContract> findByEmploymentType(
            EmploymentType employmentType
    );

    // Find contracts expiring within a date range
    List<EmploymentContract> findByEndDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Find active contracts for an employee
    List<EmploymentContract> findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID employeeId,
            ContractStatus status,
            LocalDate currentDate1,
            LocalDate currentDate2
    );
}