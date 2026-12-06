package com.erp.hrm.position.mapper;

import com.erp.hrm.department.entity.Department;
import com.erp.hrm.position.dto.PositionRequest;
import com.erp.hrm.position.dto.PositionResponse;
import com.erp.hrm.position.entity.Position;
import org.springframework.stereotype.Component;

@Component
public class PositionMapper {

    public Position toEntity(PositionRequest request, Department department) {

        Position position = new Position();

        position.setPositionCode(request.positionCode());
        position.setTitle(request.title());
        position.setDescription(request.description());
        position.setDepartment(department);

        return position;
    }

    public PositionResponse toResponse(Position position) {
        Department department = position.getDepartment();

        return new PositionResponse(
                position.getId(),
                position.getPositionCode(),
                position.getTitle(),
                position.getDescription(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                position.getStatus(),
                position.getCreatedAt(),
                position.getUpdatedAt()
        );
    }

    public void updateEntity(
            Position position,
            PositionRequest request,
            Department department
    ) {

        position.setPositionCode(request.positionCode());
        position.setTitle(request.title());
        position.setDescription(request.description());
        position.setDepartment(department);
    }
}