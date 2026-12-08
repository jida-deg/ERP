package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.payroll.dto.PayrollItemRequest;
import com.erp.hrm.payroll.dto.PayrollItemResponse;
import com.erp.hrm.payroll.entity.EmployeeSalaryAssignment;
import com.erp.hrm.payroll.entity.PayrollItem;
import com.erp.hrm.payroll.entity.PayrollRecord;
import com.erp.hrm.payroll.entity.PayrollStatus;
import com.erp.hrm.payroll.entity.SalaryComponent;
import com.erp.hrm.payroll.entity.SalaryAssignmentStatus;
import com.erp.hrm.payroll.mapper.PayrollItemMapper;
import com.erp.hrm.payroll.repository.EmployeeSalaryAssignmentRepository;
import com.erp.hrm.payroll.repository.PayrollItemRepository;
import com.erp.hrm.payroll.repository.PayrollRecordRepository;
import com.erp.hrm.payroll.repository.SalaryComponentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollItemServiceImpl implements PayrollItemService {

    private final PayrollItemRepository payrollItemRepository;
    private final PayrollRecordRepository payrollRecordRepository;
    private final SalaryComponentRepository salaryComponentRepository;
    private final PayrollItemMapper payrollItemMapper;
    private final EmployeeSalaryAssignmentRepository assignmentRepository;

    @Override
    public PayrollItemResponse createPayrollItem(PayrollItemRequest request) {

        PayrollRecord payrollRecord = getPayrollRecord(
                request.payrollRecordId()
        );

        validateEditable(payrollRecord);

        SalaryComponent salaryComponent = null;

        if (request.salaryComponentId() != null) {
            salaryComponent = salaryComponentRepository
                    .findById(request.salaryComponentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Salary component not found: "
                                    + request.salaryComponentId()
                    ));

            if (!salaryComponent.getActive()) {
                throw new IllegalStateException(
                        "Cannot use an inactive salary component."
                );
            }

            if (!salaryComponent.getSalaryStructure().getId()
                    .equals(getAssignedStructureId(payrollRecord))) {
                throw new IllegalArgumentException(
                        "Salary component does not belong to the "
                                + "employee's assigned salary structure."
                );
            }
        }

        PayrollItem item = payrollItemMapper.toEntity(
                request,
                payrollRecord,
                salaryComponent
        );

        PayrollItem savedItem = payrollItemRepository.save(item);

        return payrollItemMapper.toResponse(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollItemResponse getPayrollItemById(UUID itemId) {

        PayrollItem item = payrollItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll item not found: " + itemId
                ));

        return payrollItemMapper.toResponse(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayrollItemResponse> getPayrollItemsByPayrollRecord(
            UUID payrollRecordId
    ) {

        getPayrollRecord(payrollRecordId);

        return payrollItemRepository
                .findByPayrollRecordId(payrollRecordId)
                .stream()
                .map(payrollItemMapper::toResponse)
                .toList();
    }

    @Override
    public void deletePayrollItem(UUID itemId) {

        PayrollItem item = payrollItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll item not found: " + itemId
                ));

        validateEditable(item.getPayrollRecord());

        payrollItemRepository.delete(item);
    }

    private PayrollRecord getPayrollRecord(UUID payrollRecordId) {

        return payrollRecordRepository.findById(payrollRecordId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll record not found: " + payrollRecordId
                ));
    }

    private void validateEditable(PayrollRecord payrollRecord) {

        if (payrollRecord.getStatus() != PayrollStatus.DRAFT) {
            throw new IllegalStateException(
                    "Payroll items can only be modified "
                            + "when the payroll record is in DRAFT status."
            );
        }
    }

    private UUID getAssignedStructureId(PayrollRecord payrollRecord) {

        LocalDate payrollDate = payrollRecord.getPayrollPeriod().getStartDate();

        List<EmployeeSalaryAssignment> assignments =
                assignmentRepository.findEffectiveAssignments(
                        payrollRecord.getEmployee().getId(),
                        SalaryAssignmentStatus.ACTIVE,
                        payrollDate
                );

        if (assignments.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No salary structure assignment found for employee: "
                            + payrollRecord.getEmployee().getId()
            );
        }

        if (assignments.size() > 1) {
            throw new IllegalStateException(
                    "Multiple active salary assignments found for employee."
            );
        }

        return assignments.get(0).getSalaryStructure().getId();
    }
}