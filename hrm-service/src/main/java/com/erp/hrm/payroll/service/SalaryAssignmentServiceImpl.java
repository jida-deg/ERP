package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.payroll.dto.SalaryAssignmentRequest;
import com.erp.hrm.payroll.dto.SalaryAssignmentResponse;
import com.erp.hrm.payroll.entity.EmployeeSalaryAssignment;
import com.erp.hrm.payroll.entity.SalaryAssignmentStatus;
import com.erp.hrm.payroll.entity.SalaryStructure;
import com.erp.hrm.payroll.mapper.EmployeeSalaryAssignmentMapper;
import com.erp.hrm.payroll.repository.EmployeeSalaryAssignmentRepository;
import com.erp.hrm.payroll.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SalaryAssignmentServiceImpl implements SalaryAssignmentService {

    private final EmployeeSalaryAssignmentRepository assignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final EmployeeSalaryAssignmentMapper assignmentMapper;

    @Override
    public SalaryAssignmentResponse createAssignment(
            SalaryAssignmentRequest request,
            UUID assignedBy
    ) {

        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found: " + request.employeeId()
                ));

        SalaryStructure structure =
                salaryStructureRepository.findById(request.salaryStructureId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Salary structure not found: "
                                        + request.salaryStructureId()
                        ));

        if (!Boolean.TRUE.equals(structure.getActive())) {
            throw new IllegalStateException(
                    "Cannot assign an inactive salary structure."
            );
        }

        validateNoOverlap(
                employee.getId(),
                request.effectiveFrom(),
                request.effectiveTo(),
                null
        );

        EmployeeSalaryAssignment assignment = assignmentMapper.toEntity(
                request,
                employee,
                structure
        );

        assignment.setAssignedBy(assignedBy);

        EmployeeSalaryAssignment saved =
                assignmentRepository.save(assignment);

        return assignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryAssignmentResponse getAssignmentById(UUID assignmentId) {

        EmployeeSalaryAssignment assignment = getAssignment(assignmentId);

        return assignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalaryAssignmentResponse> getEmployeeAssignments(
            UUID employeeId
    ) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found: " + employeeId
            );
        }

        return assignmentRepository
                .findByEmployeeIdOrderByEffectiveFromDesc(employeeId)
                .stream()
                .map(assignmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryAssignmentResponse getEffectiveAssignment(
            UUID employeeId,
            LocalDate date
    ) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found: " + employeeId
            );
        }

        List<EmployeeSalaryAssignment> assignments =
                assignmentRepository.findEffectiveAssignments(
                        employeeId,
                        SalaryAssignmentStatus.ACTIVE,
                        date
                );

        if (assignments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No effective salary assignment found for employee: "
                            + employeeId
            );
        }

        if (assignments.size() > 1) {
            throw new IllegalStateException(
                    "Multiple effective salary assignments found for employee: "
                            + employeeId
            );
        }

        return assignmentMapper.toResponse(assignments.get(0));
    }

    @Override
    public SalaryAssignmentResponse deactivateAssignment(UUID assignmentId) {

        EmployeeSalaryAssignment assignment = getAssignment(assignmentId);

        if (assignment.getStatus() == SalaryAssignmentStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Salary assignment is already inactive."
            );
        }

        assignment.setStatus(SalaryAssignmentStatus.INACTIVE);

        return assignmentMapper.toResponse(
                assignmentRepository.save(assignment)
        );
    }

    private EmployeeSalaryAssignment getAssignment(UUID assignmentId) {

        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salary assignment not found: " + assignmentId
                ));
    }

    private void validateNoOverlap(
            UUID employeeId,
            LocalDate newStart,
            LocalDate newEnd,
            UUID excludedAssignmentId
    ) {

        List<EmployeeSalaryAssignment> existingAssignments =
                assignmentRepository
                        .findByEmployeeIdAndStatus(
                                employeeId,
                                SalaryAssignmentStatus.ACTIVE
                        );

        boolean overlaps = existingAssignments.stream()
                .filter(a -> !a.getId().equals(excludedAssignmentId))
                .anyMatch(existing -> {

                    LocalDate existingEnd = existing.getEffectiveTo() != null
                            ? existing.getEffectiveTo()
                            : LocalDate.MAX;

                    LocalDate requestedEnd = newEnd != null
                            ? newEnd
                            : LocalDate.MAX;

                    return !newStart.isAfter(existingEnd)
                            && !requestedEnd.isBefore(
                                    existing.getEffectiveFrom()
                            );
                });

        if (overlaps) {
            throw new IllegalStateException(
                    "This employee already has an active salary assignment "
                            + "covering the requested dates."
            );
        }
    }
}