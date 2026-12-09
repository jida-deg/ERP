package com.erp.hrm.leave.repository;

import com.erp.hrm.leave.entity.LeaveRequest;
import com.erp.hrm.leave.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, UUID>,
                JpaSpecificationExecutor<LeaveRequest> {

    // Find leave requests belonging to an employee
    List<LeaveRequest> findByEmployeeId(UUID employeeId);

    // Find requests by status
    List<LeaveRequest> findByStatus(LeaveStatus status);

    // Find an employee's requests by status
    List<LeaveRequest> findByEmployeeIdAndStatus(
            UUID employeeId,
            LeaveStatus status
    );

    // Check for overlapping pending or approved leave
    boolean existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID employeeId,
            List<LeaveStatus> statuses,
            java.time.LocalDate endDate,
            java.time.LocalDate startDate
    );
}