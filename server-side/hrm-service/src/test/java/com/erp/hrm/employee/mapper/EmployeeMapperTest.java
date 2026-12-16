package com.erp.hrm.employee.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.erp.hrm.employee.dto.EmployeeRequest;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmploymentStatus;
import com.erp.hrm.employee.entity.EmploymentType;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    void updateEntityFromRequestUpdatesRequestFieldsAndPreservesStatus() {
        Employee employee = new Employee();
        employee.setEmployeeCode("EMP-001");
        employee.setEmploymentStatus(EmploymentStatus.ON_LEAVE);

        EmployeeRequest request = new EmployeeRequest(
                "EMP-002",
                "Ava",
                "Bekele",
                LocalDate.of(1990, 1, 1),
                "ava@example.com",
                "555-0100",
                LocalDate.of(2020, 1, 1),
                EmploymentType.PERMANENT,
                null,
                null,
                false
        );

        mapper.updateEntityFromRequest(request, employee);

        assertEquals("EMP-002", employee.getEmployeeCode());
        assertEquals("Ava", employee.getFirstName());
        assertEquals(EmploymentType.PERMANENT, employee.getEmploymentType());
        assertEquals(EmploymentStatus.ON_LEAVE, employee.getEmploymentStatus());
    }
}
