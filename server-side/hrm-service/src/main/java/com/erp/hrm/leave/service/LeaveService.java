package com.erp.hrm.leave.service;

import com.erp.hrm.leave.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface LeaveService {

    // Leave requests
    LeaveRequestResponse createLeaveRequest(
            LeaveRequestCreateRequest request);

    LeaveRequestResponse getLeaveRequestById(UUID id);

    Page<LeaveRequestResponse> getAllLeaveRequests(
            LeaveSearchCriteria criteria,
            Pageable pageable);

    List<LeaveRequestResponse> getEmployeeLeaveRequests(
            UUID employeeId);

    void cancelLeaveRequest(UUID requestId);

    void cancelEmployeeLeaveRequest(UUID requestId, UUID employeeId);

    // Leave balances
    List<LeaveBalanceResponse> getEmployeeLeaveBalances(
            UUID employeeId,
            Integer year);

    // Leave types
    LeaveTypeResponse createLeaveType(
            LeaveTypeRequest request);
    

    List<LeaveTypeResponse> getAllLeaveTypes();

    LeaveRequestResponse approveOrRejectLeaveRequest(
            UUID requestId,
            LeaveApprovalRequest request,
            UUID approverId
    );
}