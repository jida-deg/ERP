package com.erp.hrm.employment.dto;

import com.erp.hrm.employment.entity.ContractStatus;
import com.erp.hrm.employment.entity.ContractType;
import com.erp.hrm.employment.entity.EmploymentType;

import java.time.LocalDate;
import java.util.UUID;

public record EmploymentSearchCriteria(

        UUID employeeId,

        ContractStatus status,

        ContractType contractType,

        EmploymentType employmentType,

        LocalDate startDate,

        LocalDate endDate

) {}