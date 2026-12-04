package com.erp.hrm.department.service;

import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;

import com.erp.hrm.department.dto.DepartmentRequest;
import com.erp.hrm.department.dto.DepartmentResponse;
import com.erp.hrm.department.dto.DepartmentSearchCriteria;
import com.erp.hrm.department.entity.Department;
import com.erp.hrm.department.entity.DepartmentStatus;
import com.erp.hrm.department.kafka.event.DepartmentCreatedEvent;
import com.erp.hrm.department.kafka.event.DepartmentDeletedEvent;
import com.erp.hrm.department.kafka.event.DepartmentUpdatedEvent;
import com.erp.hrm.department.kafka.producer.DepartmentEventProducer;
import com.erp.hrm.department.mapper.DepartmentMapper;
import com.erp.hrm.department.repository.DepartmentRepository;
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
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final DepartmentEventProducer departmentEventProducer;

    // Create department
    @Override
    public DepartmentResponse createDepartment(DepartmentRequest request) {

        validateUniqueDepartment(
                request.departmentCode(),
                request.name()
        );

        Department department = departmentMapper.toEntity(request);

        department.setParentDepartment(
                findParentDepartment(request.parentDepartmentId(), null)
        );

        department.setStatus(DepartmentStatus.ACTIVE);

        Department savedDepartment =
                departmentRepository.save(department);

        departmentEventProducer.publishDepartmentCreated(
                DepartmentCreatedEvent.from(savedDepartment)
        );

        return departmentMapper.toResponse(savedDepartment);
    }

    // Get department by ID
    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(UUID id) {

        Department department = findDepartmentById(id);

        return departmentMapper.toResponse(department);
    }

    // Get all departments
    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(Pageable pageable) {

        return departmentRepository.findAll(pageable)
                .map(departmentMapper::toResponse);
    }

    // Search departments
    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> searchDepartments(
            DepartmentSearchCriteria criteria,
            Pageable pageable) {

        Specification<Department> specification =
            (root, query, cb) -> cb.conjunction();

        if (criteria.departmentCode() != null
                && !criteria.departmentCode().isBlank()) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("departmentCode"),
                                    criteria.departmentCode()
                            )
            );
        }

        if (criteria.name() != null && !criteria.name().isBlank()) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(
                                    cb.lower(root.get("name")),
                                    "%" + criteria.name().toLowerCase() + "%"
                            )
            );
        }

        if (criteria.status() != null) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("status"), criteria.status())
            );
        }

        if (criteria.parentDepartmentId() != null) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("parentDepartment").get("id"),
                                    criteria.parentDepartmentId()
                            )
            );
        }

        return departmentRepository.findAll(specification, pageable)
                .map(departmentMapper::toResponse);
    }

    // Update department
    @Override
    public DepartmentResponse updateDepartment(
            UUID id,
            DepartmentRequest request) {

        Department department = findDepartmentById(id);

        validateUniqueDepartmentForUpdate(
                request.departmentCode(),
                request.name(),
                id
        );

        Department parent = findParentDepartment(
                request.parentDepartmentId(),
                id
        );

        departmentMapper.updateEntity(department, request);

        department.setParentDepartment(parent);

        Department updatedDepartment =
                departmentRepository.save(department);

        departmentEventProducer.publishDepartmentUpdated(
                DepartmentUpdatedEvent.from(updatedDepartment)
        );

        return departmentMapper.toResponse(updatedDepartment);
    }

    // Activate or deactivate department
    @Override
    public DepartmentResponse updateDepartmentStatus(
            UUID id,
            boolean active) {

        Department department = findDepartmentById(id);

        department.setStatus(
                active
                        ? DepartmentStatus.ACTIVE
                        : DepartmentStatus.INACTIVE
        );

        Department updatedDepartment =
                departmentRepository.save(department);

        departmentEventProducer.publishDepartmentUpdated(
                DepartmentUpdatedEvent.from(updatedDepartment)
        );

        return departmentMapper.toResponse(updatedDepartment);
    }

    // Delete department
    @Override
    public void deleteDepartment(UUID id) {

        Department department = findDepartmentById(id);

        if (departmentRepository.existsByParentDepartmentId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a department that has child departments"
            );
        }

        departmentEventProducer.publishDepartmentDeleted(
                DepartmentDeletedEvent.from(department)
        );

        departmentRepository.delete(department);
    }

    // Find department by ID
    private Department findDepartmentById(UUID id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }

    // Find and validate parent department
    private Department findParentDepartment(
            UUID parentId,
            UUID currentDepartmentId) {

        if (parentId == null) {
            return null;
        }

        if (parentId.equals(currentDepartmentId)) {
            throw new IllegalArgumentException(
                    "A department cannot be its own parent"
            );
        }

        Department parent = findDepartmentById(parentId);

        if (parent.getStatus() != DepartmentStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Parent department must be active"
            );
        }

        // Prevent circular department hierarchy
        Department current = parent;

        while (current != null) {

            if (current.getId().equals(currentDepartmentId)) {
                throw new IllegalArgumentException(
                        "Circular department hierarchy is not allowed"
                );
            }

            current = current.getParentDepartment();
        }

        return parent;
    }

    // Validate duplicate code and name when creating
    private void validateUniqueDepartment(
            String departmentCode,
            String name) {

        if (departmentRepository.existsByDepartmentCode(departmentCode)) {
            throw new DuplicateResourceException(
                    "Department code already exists: " + departmentCode
            );
        }

        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "Department name already exists: " + name
            );
        }
    }

    // Validate duplicate code and name when updating
    private void validateUniqueDepartmentForUpdate(
            String departmentCode,
            String name,
            UUID id) {

        if (departmentRepository.existsByDepartmentCodeAndIdNot(
                departmentCode, id)) {

            throw new DuplicateResourceException(
                    "Department code already exists: " + departmentCode
            );
        }

        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(
                name, id)) {

            throw new DuplicateResourceException(
                    "Department name already exists: " + name
            );
        }
    }
}