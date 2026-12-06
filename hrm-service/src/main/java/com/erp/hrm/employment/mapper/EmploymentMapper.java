package com.erp.hrm.employment.mapper;

import com.erp.hrm.employee.entity.Employee;

import com.erp.hrm.employment.dto.EmploymentContractRequest;
import com.erp.hrm.employment.dto.EmploymentContractResponse;
import com.erp.hrm.employment.dto.EmploymentHistoryResponse;

import com.erp.hrm.employment.entity.EmploymentContract;
import com.erp.hrm.employment.entity.EmploymentHistory;

import org.springframework.stereotype.Component;

@Component
public class EmploymentMapper {

    // ==========================================
    // EMPLOYMENT CONTRACT MAPPING
    // ==========================================

    public EmploymentContract toContractEntity(
            EmploymentContractRequest request,
            Employee employee
    ) {

        return EmploymentContract.builder()
                .employee(employee)
                .contractNumber(request.contractNumber())
                .contractType(request.contractType())
                .employmentType(request.employmentType())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .probationStartDate(request.probationStartDate())
                .probationEndDate(request.probationEndDate())
                .basicSalary(request.basicSalary())
                .currency(request.currency())
                .jobDescription(request.jobDescription())
                .termsAndConditions(request.termsAndConditions())
                .build();
    }

    public void updateContract(
            EmploymentContract contract,
            EmploymentContractRequest request
    ) {

        contract.setContractNumber(request.contractNumber());
        contract.setContractType(request.contractType());
        contract.setEmploymentType(request.employmentType());
        contract.setStartDate(request.startDate());
        contract.setEndDate(request.endDate());
        contract.setProbationStartDate(request.probationStartDate());
        contract.setProbationEndDate(request.probationEndDate());
        contract.setBasicSalary(request.basicSalary());
        contract.setCurrency(request.currency());
        contract.setJobDescription(request.jobDescription());
        contract.setTermsAndConditions(request.termsAndConditions());
    }

    public EmploymentContractResponse toContractResponse(
            EmploymentContract contract
    ) {

        Employee employee = contract.getEmployee();

        return new EmploymentContractResponse(
                contract.getId(),
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName() + " " + employee.getLastName(),
                contract.getContractNumber(),
                contract.getContractType(),
                contract.getEmploymentType(),
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getProbationStartDate(),
                contract.getProbationEndDate(),
                contract.getBasicSalary(),
                contract.getCurrency(),
                contract.getStatus(),
                contract.getJobDescription(),
                contract.getTermsAndConditions(),
                contract.getCreatedAt(),
                contract.getUpdatedAt()
        );
    }

    // ==========================================
    // EMPLOYMENT HISTORY MAPPING
    // ==========================================

    public EmploymentHistoryResponse toHistoryResponse(
            EmploymentHistory history
    ) {

        Employee employee = history.getEmployee();

        return new EmploymentHistoryResponse(
                history.getId(),
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName() + " " + employee.getLastName(),
                history.getContract() != null
                        ? history.getContract().getId()
                        : null,
                history.getChangeType(),
                history.getPreviousValue(),
                history.getNewValue(),
                history.getEffectiveDate(),
                history.getReason(),
                history.getChangedBy(),
                history.getCreatedAt()
        );
    }
}