package com.erp.hrm.payroll.service;

import com.erp.hrm.payroll.dto.SalaryAssignmentRequest;
import com.erp.hrm.payroll.dto.SalaryAssignmentResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface SalaryAssignmentService {

    SalaryAssignmentResponse createAssignment(
            SalaryAssignmentRequest request,
            UUID assignedBy
    );

    SalaryAssignmentResponse getAssignmentById(UUID assignmentId);

    List<SalaryAssignmentResponse> getEmployeeAssignments(
            UUID employeeId
    );

    SalaryAssignmentResponse getEffectiveAssignment(
            UUID employeeId,
            LocalDate date
    );

    SalaryAssignmentResponse deactivateAssignment(UUID assignmentId);
}