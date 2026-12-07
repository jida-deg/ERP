package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.payroll.dto.*;
import com.erp.hrm.payroll.entity.*;
import com.erp.hrm.payroll.mapper.PayrollMapper;
import com.erp.hrm.payroll.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollServiceImpl implements PayrollService {

    private final SalaryStructureRepository structureRepository;
    private final SalaryComponentRepository componentRepository;
    private final PayrollPeriodRepository periodRepository;
    private final PayrollRecordRepository recordRepository;

    private final PayrollMapper payrollMapper;

    // SALARY STRUCTURES

    @Override
    public SalaryStructureResponse createSalaryStructure(
            SalaryStructureRequest request
    ) {

        if (structureRepository.existsByName(request.name())) {
            throw new DuplicateResourceException(
                    "Salary structure already exists: " + request.name()
            );
        }

        SalaryStructure structure =
                payrollMapper.toSalaryStructureEntity(request);

        return payrollMapper.toSalaryStructureResponse(
                structureRepository.save(structure)
        );
    }

    @Override
    public SalaryStructureResponse updateSalaryStructure(
            UUID id,
            SalaryStructureRequest request
    ) {

        SalaryStructure structure = getStructure(id);

        structureRepository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Salary structure name already exists"
                    );
                });

        payrollMapper.updateSalaryStructure(structure, request);

        return payrollMapper.toSalaryStructureResponse(
                structureRepository.save(structure)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryStructureResponse getSalaryStructureById(UUID id) {

        return payrollMapper.toSalaryStructureResponse(
                getStructure(id)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalaryStructureResponse> getAllSalaryStructures() {

        return structureRepository.findAll()
                .stream()
                .map(payrollMapper::toSalaryStructureResponse)
                .toList();
    }


    // SALARY COMPONENTS

    @Override
    public SalaryComponentResponse createSalaryComponent(
            SalaryComponentRequest request
    ) {

        SalaryStructure structure = getStructure(
                request.salaryStructureId()
        );

        validateComponent(request);

        if (componentRepository
                .existsBySalaryStructureIdAndComponentNameIgnoreCase(
                        structure.getId(),
                        request.componentName()
                )) {

            throw new DuplicateResourceException(
                    "Component already exists in this salary structure"
            );
        }

        SalaryComponent component =
                payrollMapper.toSalaryComponentEntity(
                        request,
                        structure
                );

        return payrollMapper.toSalaryComponentResponse(
                componentRepository.save(component)
        );
    }

    @Override
    public SalaryComponentResponse updateSalaryComponent(
            UUID id,
            SalaryComponentRequest request
    ) {

        SalaryComponent component = getComponent(id);

        validateComponent(request);

        if (!component.getSalaryStructure().getId()
                .equals(request.salaryStructureId())) {

            throw new IllegalArgumentException(
                    "A component cannot be moved to another salary structure"
            );
        }

        componentRepository
                .findBySalaryStructureIdAndComponentNameIgnoreCase(
                        request.salaryStructureId(),
                        request.componentName()
                )
                .stream()
                .filter(existing -> !existing.getId().equals(id))
                .findFirst()
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Component name already exists"
                    );
                });

        payrollMapper.updateSalaryComponent(component, request);

        return payrollMapper.toSalaryComponentResponse(
                componentRepository.save(component)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalaryComponentResponse> getSalaryComponents(
            UUID salaryStructureId
    ) {

        getStructure(salaryStructureId);

        return componentRepository
                .findBySalaryStructureId(salaryStructureId)
                .stream()
                .map(payrollMapper::toSalaryComponentResponse)
                .toList();
    }


    // PAYROLL PERIODS

    @Override
    public PayrollPeriodResponse createPayrollPeriod(
            PayrollPeriodRequest request
    ) {

        validatePeriodDates(
                request.startDate(),
                request.endDate()
        );

        if (periodRepository.existsByPeriodName(request.periodName())) {
            throw new DuplicateResourceException(
                    "Payroll period already exists: " + request.periodName()
            );
        }

        boolean overlapping =
                periodRepository
                        .existsByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                request.endDate(),
                                request.startDate()
                        );

        if (overlapping) {
            throw new IllegalArgumentException(
                    "Payroll period overlaps an existing period"
            );
        }

        PayrollPeriod period =
                payrollMapper.toPayrollPeriodEntity(request);

        return payrollMapper.toPayrollPeriodResponse(
                periodRepository.save(period)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollPeriodResponse getPayrollPeriodById(UUID id) {

        return payrollMapper.toPayrollPeriodResponse(
                getPeriod(id)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollPeriodResponse> getAllPayrollPeriods() {

        return periodRepository.findAll()
                .stream()
                .map(payrollMapper::toPayrollPeriodResponse)
                .toList();
    }

    
    // PAYROLL RECORDS

    @Override
    @Transactional(readOnly = true)
    public List<PayrollRecordResponse> getPayrollRecords(
            PayrollSearchCriteria criteria
    ) {

        return recordRepository.findAll()
                .stream()
                .filter(record ->
                        criteria.employeeId() == null
                        || record.getEmployee().getId()
                                .equals(criteria.employeeId())
                )
                .filter(record ->
                        criteria.payrollPeriodId() == null
                        || record.getPayrollPeriod().getId()
                                .equals(criteria.payrollPeriodId())
                )
                .filter(record ->
                        criteria.status() == null
                        || record.getStatus() == criteria.status()
                )
                .map(payrollMapper::toPayrollRecordResponse)
                .toList();
    }

    // HELPER METHODS

    private SalaryStructure getStructure(UUID id) {

        return structureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salary structure not found: " + id
                ));
    }

    private SalaryComponent getComponent(UUID id) {

        return componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salary component not found: " + id
                ));
    }

    private PayrollPeriod getPeriod(UUID id) {

        return periodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll period not found: " + id
                ));
    }

    private void validateComponent(SalaryComponentRequest request) {

        if (request.calculationType() == CalculationType.FIXED) {

            if (request.amount() == null || request.percentage() != null) {
                throw new IllegalArgumentException(
                        "FIXED components require amount only"
                );
            }

        } else if (request.calculationType() == CalculationType.PERCENTAGE) {

            if (request.percentage() == null || request.amount() != null) {
                throw new IllegalArgumentException(
                        "PERCENTAGE components require percentage only"
                );
            }
        }
    }

    private void validatePeriodDates(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate
    ) {

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Payroll period end date cannot be before start date"
            );
        }
    }
}