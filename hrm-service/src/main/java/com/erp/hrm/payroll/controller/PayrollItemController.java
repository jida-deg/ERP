package com.erp.hrm.payroll.controller;

import com.erp.hrm.payroll.dto.PayrollItemRequest;
import com.erp.hrm.payroll.dto.PayrollItemResponse;
import com.erp.hrm.payroll.service.PayrollItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/items")
@RequiredArgsConstructor
public class PayrollItemController {

    private final PayrollItemService payrollItemService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public PayrollItemResponse createPayrollItem(
            @Valid @RequestBody PayrollItemRequest request
    ) {
        return payrollItemService.createPayrollItem(request);
    }

    @GetMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public PayrollItemResponse getPayrollItemById(
            @PathVariable UUID itemId
    ) {
        return payrollItemService.getPayrollItemById(itemId);
    }

    @GetMapping("/record/{payrollRecordId}")
    @PreAuthorize("hasAnyRole('HR_STAFF', 'HR_MANAGER', 'HR_ADMIN')")
    public List<PayrollItemResponse> getPayrollItemsByPayrollRecord(
            @PathVariable UUID payrollRecordId
    ) {
        return payrollItemService.getPayrollItemsByPayrollRecord(
                payrollRecordId
        );
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'HR_ADMIN')")
    public void deletePayrollItem(
            @PathVariable UUID itemId
    ) {
        payrollItemService.deletePayrollItem(itemId);
    }
}