package com.erp.hrm.leave.mapper;

import com.erp.hrm.leave.dto.*;
import com.erp.hrm.leave.entity.LeaveBalance;
import com.erp.hrm.leave.entity.LeaveRequest;
import com.erp.hrm.leave.entity.LeaveType;

import org.springframework.stereotype.Component;

@Component
public class LeaveMapper {

    // Convert LeaveRequest entity to response DTO
    public LeaveRequestResponse toRequestResponse(
            LeaveRequest request) {

        return new LeaveRequestResponse(
                request.getId(),

                request.getEmployee().getId(),
                request.getEmployee().getEmployeeCode(),
                request.getEmployee().getFirstName()
                        + " " + request.getEmployee().getLastName(),

                request.getLeaveType().getId(),
                request.getLeaveType().getName(),

                request.getStartDate(),
                request.getEndDate(),
                request.getTotalDays(),
                request.getReason(),
                request.getStatus(),

                request.getApprovedBy(),
                request.getApprovedAt(),
                request.getRejectionReason(),

                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }

    // Convert LeaveBalance entity to response DTO
    public LeaveBalanceResponse toBalanceResponse(
            LeaveBalance balance) {

        return new LeaveBalanceResponse(
                balance.getId(),

                balance.getEmployee().getId(),
                balance.getEmployee().getEmployeeCode(),
                balance.getEmployee().getFirstName()
                        + " " + balance.getEmployee().getLastName(),

                balance.getLeaveType().getId(),
                balance.getLeaveType().getName(),

                balance.getYear(),

                balance.getEntitledDays(),
                balance.getUsedDays(),
                balance.getRemainingDays()
        );
    }

    // Convert LeaveTypeRequest DTO to LeaveType entity
    public LeaveType toLeaveTypeEntity(
            LeaveTypeRequest request) {

        LeaveType leaveType = new LeaveType();

        leaveType.setCode(request.code());
        leaveType.setName(request.name());
        leaveType.setDescription(request.description());
        leaveType.setDefaultDays(request.defaultDays());
        leaveType.setPaid(request.paid());
        leaveType.setActive(request.active());

        return leaveType;
    }

    // Update existing LeaveType entity
    public void updateLeaveType(
            LeaveType leaveType,
            LeaveTypeRequest request) {

        leaveType.setCode(request.code());
        leaveType.setName(request.name());
        leaveType.setDescription(request.description());
        leaveType.setDefaultDays(request.defaultDays());
        leaveType.setPaid(request.paid());
        leaveType.setActive(request.active());
    }

    public LeaveTypeResponse toLeaveTypeResponse(
        LeaveType leaveType) {

    return new LeaveTypeResponse(
            leaveType.getId(),
            leaveType.getCode(),
            leaveType.getName(),
            leaveType.getDescription(),
            leaveType.getDefaultDays(),
            leaveType.getPaid(),
            leaveType.getActive()
    );
}
}