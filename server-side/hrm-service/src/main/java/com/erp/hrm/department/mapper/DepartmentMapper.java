package com.erp.hrm.department.mapper;

import com.erp.hrm.department.dto.DepartmentRequest;
import com.erp.hrm.department.dto.DepartmentResponse;
import com.erp.hrm.department.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    // Convert DepartmentRequest to Department entity
    public Department toEntity(DepartmentRequest request) {

        Department department = new Department();

        department.setDepartmentCode(request.departmentCode());
        department.setName(request.name());
        department.setDescription(request.description());

        return department;
    }

    // Convert Department entity to DepartmentResponse
    public DepartmentResponse toResponse(Department department) {

        return new DepartmentResponse(
                department.getId(),
                department.getDepartmentCode(),
                department.getName(),
                department.getDescription(),
                department.getParentDepartment() != null
                        ? department.getParentDepartment().getId()
                        : null,
                department.getParentDepartment() != null
                        ? department.getParentDepartment().getName()
                        : null,
                department.getStatus(),
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }

    // Update an existing Department entity
    public void updateEntity(
            Department department,
            DepartmentRequest request
    ) {

        department.setDepartmentCode(request.departmentCode());
        department.setName(request.name());
        department.setDescription(request.description());
    }
}