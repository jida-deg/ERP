package com.erp.hrm.employee.mapper;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.dto.EmployeeResponse;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentStatus;
// import com.erp.hrm.employee.entity.EmploymentType;

import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    // Convert EmployeeRequest into Employee entity
    public Employee toEntity(EmployeeRequest request) {

        Employee employee = new Employee();

        copyRequestFields(request, employee);

        // New employees start with ACTIVE status
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);

        return employee;
    }

    public void updateEntityFromRequest(EmployeeRequest request, Employee employee) {

        copyRequestFields(request, employee);
    }
       public void deleteEmployee(Employee employee) {
        // Set the employment status to INACTIVE instead of deleting the record
        employee.setEmploymentStatus(EmploymentStatus.INACTIVE);
    }

    private void copyRequestFields(EmployeeRequest request, Employee employee) {

        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setBirthDate(request.birthDate());
        employee.setEmail(request.email());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setHireDate(request.hireDate());
        employee.setEmploymentType(request.employmentType());
        employee.setDepartmentId(request.departmentId());
        employee.setPositionId(request.positionId());
    }
 

    // Convert Employee entity into EmployeeResponse
    public EmployeeResponse toResponse(Employee employee) {

        return new EmployeeResponse(

                employee.getId(),

                employee.getEmployeeCode(),

                employee.getFirstName(),

                employee.getLastName(),

                employee.getBirthDate(),

                employee.getEmail(),

                employee.getPhoneNumber(),

                employee.getHireDate(),

                employee.getEmploymentStatus(),

                employee.getEmploymentType(),

                employee.getDepartmentId(),

                employee.getPositionId(),

                employee.getKeycloakUserId(),

                employee.getAccountStatus(),

                employee.getCreatedAt(),

                employee.getUpdatedAt()
        );
    }
}