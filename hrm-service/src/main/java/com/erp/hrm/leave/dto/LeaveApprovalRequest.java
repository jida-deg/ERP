package com.erp.hrm.leave.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeaveApprovalRequest(

        @NotNull
        Boolean approved,
        @Size(max = 1000)
        String rejectionReason

) {}