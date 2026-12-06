package com.erp.hrm.position.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.erp.hrm.department.entity.Department;
import com.erp.hrm.position.dto.PositionRequest;
import com.erp.hrm.position.dto.PositionResponse;
import com.erp.hrm.position.entity.Position;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PositionMapperTest {

    private final PositionMapper mapper = new PositionMapper();

    @Test
    void mapsRequestTitleAndDepartmentToEntity() {
        Department department = new Department();
        department.setName("Engineering");
        PositionRequest request = new PositionRequest(
                "ENG-001",
                "Software Engineer",
                "Builds software",
                UUID.randomUUID()
        );

        Position position = mapper.toEntity(request, department);

        assertEquals("Software Engineer", position.getTitle());
        assertSame(department, position.getDepartment());
    }

    @Test
    void mapsPositionAndDepartmentToResponse() {
        Department department = new Department();
        department.setName("Engineering");
        Position position = new Position();
        position.setPositionCode("ENG-001");
        position.setTitle("Software Engineer");
        position.setDepartment(department);

        PositionResponse response = mapper.toResponse(position);

        assertEquals("Software Engineer", response.title());
        assertEquals("Engineering", response.departmentName());
    }
}
