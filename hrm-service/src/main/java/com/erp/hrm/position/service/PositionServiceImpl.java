package com.erp.hrm.position.service;

import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.department.entity.Department;
import com.erp.hrm.department.repository.DepartmentRepository;
import com.erp.hrm.kafka.event.position.PositionCreatedEvent;
import com.erp.hrm.kafka.event.position.PositionDeletedEvent;
import com.erp.hrm.kafka.event.position.PositionUpdatedEvent;
import com.erp.hrm.position.dto.PositionRequest;
import com.erp.hrm.position.dto.PositionResponse;
import com.erp.hrm.position.dto.PositionSearchCriteria;
import com.erp.hrm.position.entity.Position;
import com.erp.hrm.position.mapper.PositionMapper;
import com.erp.hrm.position.producer.PositionEventProducer;
import com.erp.hrm.position.repository.PositionRepository;
import com.erp.hrm.position.specification.PositionSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PositionServiceImpl implements PositionService {

    private final PositionRepository positionRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionMapper positionMapper;
    private final PositionEventProducer positionEventProducer;

    @Override
    public PositionResponse createPosition(PositionRequest request) {

        if (positionRepository.existsByPositionCode(request.positionCode())) {
            throw new DuplicateResourceException(
                    "Position code already exists: " + request.positionCode()
            );
        }

        Department department = findDepartment(request.departmentId());

        Position position = positionMapper.toEntity(request, department);

        Position savedPosition = positionRepository.save(position);

        positionEventProducer.publishPositionCreated(
                PositionCreatedEvent.from(savedPosition)
        );

        return positionMapper.toResponse(savedPosition);
    }

    @Override
    @Transactional(readOnly = true)
    public PositionResponse getPositionById(UUID id) {

        Position position = findPosition(id);

        return positionMapper.toResponse(position);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PositionResponse> getAllPositions(
            PositionSearchCriteria criteria,
            Pageable pageable
    ) {

        Specification<Position> specification =
                PositionSpecification.withFilters(criteria);

        return positionRepository.findAll(specification, pageable)
                .map(positionMapper::toResponse);
    }

    @Override
    public PositionResponse updatePosition(UUID id, PositionRequest request) {

        Position position = findPosition(id);

        if (!position.getPositionCode().equals(request.positionCode())
                && positionRepository.existsByPositionCode(request.positionCode())) {

            throw new DuplicateResourceException(
                    "Position code already exists: " + request.positionCode()
            );
        }

        Department department = findDepartment(request.departmentId());

        positionMapper.updateEntity(position, request, department);

        Position updatedPosition = positionRepository.save(position);

        positionEventProducer.publishPositionUpdated(
                PositionUpdatedEvent.from(updatedPosition)
        );

        return positionMapper.toResponse(updatedPosition);
    }

    @Override
    public void deletePosition(UUID id) {

        Position position = findPosition(id);

        positionEventProducer.publishPositionDeleted(
                PositionDeletedEvent.from(position)
        );

        positionRepository.delete(position);
    }

    private Position findPosition(UUID id) {

        return positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Position not found with ID: " + id
                ));
    }

    private Department findDepartment(UUID departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + departmentId
                ));
    }
}