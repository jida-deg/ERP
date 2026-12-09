package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.service.PayrollApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/approval")
@RequiredArgsConstructor
public class PayrollApprovalController {

    private final PayrollApprovalService payrollApprovalService;

    @PostMapping("/periods/{payrollPeriodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public void approvePayroll(
            @PathVariable UUID payrollPeriodId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            Jwt jwt) {

        UUID approvedBy = UUID.fromString(jwt.getSubject());

        payrollApprovalService.approvePayroll(
                payrollPeriodId,
                approvedBy
        );
    }
}