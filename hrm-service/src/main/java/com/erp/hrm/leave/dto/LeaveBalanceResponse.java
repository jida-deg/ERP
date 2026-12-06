package com.erp.hrm.leave.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LeaveBalanceResponse(

        UUID id,

        UUID employeeId,
        String employeeCode,
        String employeeName,

        UUID leaveTypeId,
        String leaveTypeName,

        Integer year,

        BigDecimal entitledDays,
        BigDecimal usedDays,
        BigDecimal remainingDays

) {}