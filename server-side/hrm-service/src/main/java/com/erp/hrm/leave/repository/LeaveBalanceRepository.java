package com.erp.hrm.leave.repository;

import com.erp.hrm.leave.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, UUID> {

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndYear(
            UUID employeeId,
            UUID leaveTypeId,
            Integer year
    );

    List<LeaveBalance> findByEmployeeIdAndYear(
            UUID employeeId,
            Integer year
    );

    boolean existsByEmployeeIdAndLeaveTypeIdAndYear(
            UUID employeeId,
            UUID leaveTypeId,
            Integer year
    );
}