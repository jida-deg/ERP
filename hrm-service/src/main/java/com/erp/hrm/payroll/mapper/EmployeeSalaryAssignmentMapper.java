package com.erp.hrm.payroll.mapper;

import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.payroll.dto.SalaryAssignmentRequest;
import com.erp.hrm.payroll.dto.SalaryAssignmentResponse;
import com.erp.hrm.payroll.entity.EmployeeSalaryAssignment;
import com.erp.hrm.payroll.entity.SalaryAssignmentStatus;
import com.erp.hrm.payroll.entity.SalaryStructure;
import org.springframework.stereotype.Component;

@Component
public class EmployeeSalaryAssignmentMapper {

    public EmployeeSalaryAssignment toEntity(
            SalaryAssignmentRequest request,
            Employee employee,
            SalaryStructure salaryStructure
    ) {
        return EmployeeSalaryAssignment.builder()
                .employee(employee)
                .salaryStructure(salaryStructure)
                .effectiveFrom(request.effectiveFrom())
                .effectiveTo(request.effectiveTo())
                .status(SalaryAssignmentStatus.ACTIVE)
                .build();
    }

    public SalaryAssignmentResponse toResponse(
            EmployeeSalaryAssignment assignment
    ) {
        Employee employee = assignment.getEmployee();
        SalaryStructure structure = assignment.getSalaryStructure();

        return new SalaryAssignmentResponse(
                assignment.getId(),

                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName() + " " + employee.getLastName(),

                structure.getId(),
                structure.getName(),
                structure.getCurrency(),

                assignment.getEffectiveFrom(),
                assignment.getEffectiveTo(),

                assignment.getStatus(),
                assignment.getAssignedBy(),

                assignment.getCreatedAt(),
                assignment.getUpdatedAt()
        );
    }
}