package com.erp.hrm.department.dto;

import com.erp.hrm.department.entity.DepartmentStatus;

import java.util.UUID;

public record DepartmentSearchCriteria(

        String departmentCode,

        String name,

        DepartmentStatus status,

        UUID parentDepartmentId

) {
}