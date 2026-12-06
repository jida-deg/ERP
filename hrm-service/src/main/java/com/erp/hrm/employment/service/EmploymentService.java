package com.erp.hrm.employment.service;

import com.erp.hrm.employment.dto.EmploymentContractRequest;
import com.erp.hrm.employment.dto.EmploymentContractResponse;
import com.erp.hrm.employment.dto.EmploymentHistoryResponse;
import com.erp.hrm.employment.dto.EmploymentSearchCriteria;
import com.erp.hrm.employment.entity.ContractStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface EmploymentService {

    // Contract operations
    EmploymentContractResponse createContract(
            EmploymentContractRequest request
    );

    EmploymentContractResponse updateContract(
            UUID contractId,
            EmploymentContractRequest request
    );

    EmploymentContractResponse getContractById(UUID contractId);

    Page<EmploymentContractResponse> getAllContracts(
            EmploymentSearchCriteria criteria,
            Pageable pageable
    );

    List<EmploymentContractResponse> getEmployeeContracts(
            UUID employeeId
    );

    EmploymentContractResponse updateContractStatus(
            UUID contractId,
            ContractStatus status,
            UUID changedBy
    );

    void deleteDraftContract(UUID contractId);

    // Employment history operations
    List<EmploymentHistoryResponse> getEmployeeEmploymentHistory(
            UUID employeeId
    );

    List<EmploymentHistoryResponse> getContractEmploymentHistory(
            UUID contractId
    );
}