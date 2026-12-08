package com.erp.hrm.payroll.service;

import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.repository.EmployeeRepository;
import com.erp.hrm.payroll.entity.*;
import com.erp.hrm.payroll.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollCalculationServiceImpl
        implements PayrollCalculationService {

    private final PayrollPeriodRepository periodRepository;
    private final PayrollRecordRepository recordRepository;
    private final PayrollItemRepository itemRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeSalaryAssignmentRepository assignmentRepository;
    private final SalaryComponentRepository componentRepository;

    @Override
    public void calculatePayroll(UUID payrollPeriodId) {

        PayrollPeriod period = getPeriod(payrollPeriodId);

        if (period.getStatus() != PayrollPeriodStatus.OPEN) {
            throw new IllegalStateException(
                    "Only OPEN payroll periods can be processed."
            );
        }

        period.setStatus(PayrollPeriodStatus.PROCESSING);

        List<Employee> employees = employeeRepository.findAll();

        for (Employee employee : employees) {
            calculateEmployee(period, employee);
        }

        period.setStatus(PayrollPeriodStatus.PROCESSED);
        period.setProcessedAt(java.time.LocalDateTime.now());
    }

    @Override
    public void calculateEmployeePayroll(
            UUID payrollPeriodId,
            UUID employeeId
    ) {

        PayrollPeriod period = getPeriod(payrollPeriodId);

        if (period.getStatus() != PayrollPeriodStatus.OPEN) {
            throw new IllegalStateException(
                    "Payroll period must be OPEN."
            );
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found: " + employeeId
                ));

        calculateEmployee(period, employee);
    }

    @Override
    public void recalculatePayroll(UUID payrollRecordId) {

        PayrollRecord record = recordRepository.findById(payrollRecordId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll record not found: " + payrollRecordId
                ));

        if (record.getStatus() != PayrollStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only DRAFT payroll records can be recalculated."
            );
        }

        PayrollPeriod period = record.getPayrollPeriod();

        if (period.getStatus() != PayrollPeriodStatus.OPEN) {
            throw new IllegalStateException(
                    "Payroll period must be OPEN for recalculation."
            );
        }

        itemRepository.findByPayrollRecordId(record.getId())
                .forEach(itemRepository::delete);

        calculateEmployee(period, record.getEmployee());
    }

    private void calculateEmployee(
            PayrollPeriod period,
            Employee employee
    ) {

        if (recordRepository.existsByPayrollPeriodIdAndEmployeeId(
                period.getId(),
                employee.getId()
        )) {
            throw new IllegalStateException(
                    "Payroll already exists for employee: "
                            + employee.getId()
            );
        }

        LocalDate payrollDate = period.getStartDate();

        List<EmployeeSalaryAssignment> assignments =
                assignmentRepository.findEffectiveAssignments(
                        employee.getId(),
                        SalaryAssignmentStatus.ACTIVE,
                        payrollDate
                );

        if (assignments.size() != 1) {
            throw new IllegalStateException(
                    "Employee must have exactly one effective salary "
                            + "assignment: " + employee.getId()
            );
        }

        EmployeeSalaryAssignment assignment = assignments.get(0);

        if (assignment.getEffectiveTo() != null
                && assignment.getEffectiveTo().isBefore(period.getEndDate())) {
            throw new IllegalStateException(
                    "Salary assignment does not cover the entire payroll period."
            );
        }

        SalaryStructure structure = assignment.getSalaryStructure();

        List<SalaryComponent> components =
                componentRepository.findBySalaryStructureIdAndActiveTrue(
                        structure.getId()
                );

        BigDecimal basicSalary = employee.getEmploymentStatus()
                == null
                ? BigDecimal.ZERO
                : getBasicSalary(employee);

        BigDecimal totalEarnings = BigDecimal.ZERO;
        BigDecimal totalDeductions = BigDecimal.ZERO;

        PayrollRecord record = PayrollRecord.builder()
                .payrollPeriod(period)
                .employee(employee)
                .basicSalary(basicSalary)
                .totalEarnings(BigDecimal.ZERO)
                .totalDeductions(BigDecimal.ZERO)
                .netSalary(BigDecimal.ZERO)
                .currency(structure.getCurrency())
                .status(PayrollStatus.DRAFT)
                .build();

        record = recordRepository.save(record);

        for (SalaryComponent component : components) {

            BigDecimal baseAmount = basicSalary;

            BigDecimal amount = calculateComponentAmount(
                    component,
                    baseAmount
            );

            PayrollItem item = PayrollItem.builder()
                    .payrollRecord(record)
                    .salaryComponent(component)
                    .componentName(component.getComponentName())
                    .componentType(component.getComponentType())
                    .calculationType(component.getCalculationType())
                    .baseAmount(baseAmount)
                    .rate(component.getCalculationType()
                            == CalculationType.PERCENTAGE
                            ? component.getPercentage()
                            : null)
                    .amount(amount)
                    .taxable(component.getTaxable())
                    .build();

            itemRepository.save(item);

            if (component.getComponentType() == ComponentType.EARNING) {
                totalEarnings = totalEarnings.add(amount);
            } else {
                totalDeductions = totalDeductions.add(amount);
            }
        }

        BigDecimal netSalary = totalEarnings.subtract(totalDeductions);

        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Net salary cannot be negative for employee: "
                            + employee.getId()
            );
        }

        record.setTotalEarnings(totalEarnings);
        record.setTotalDeductions(totalDeductions);
        record.setNetSalary(netSalary);
        record.setStatus(PayrollStatus.PROCESSED);
        record.setProcessedAt(java.time.LocalDateTime.now());

        recordRepository.save(record);
    }

    private BigDecimal calculateComponentAmount(
            SalaryComponent component,
            BigDecimal baseAmount
    ) {

        BigDecimal amount;

        if (component.getCalculationType() == CalculationType.FIXED) {

            amount = component.getAmount();

        } else {

            amount = baseAmount
                    .multiply(component.getPercentage())
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getBasicSalary(Employee employee) {
        /*
         * Replace this with the approved salary source.
         * Do not use an arbitrary default or assume that
         * the employee's current contract salary is always
         * valid for the whole payroll period.
         */
        throw new UnsupportedOperationException(
                "Basic salary source must be connected to the "
                        + "effective employment contract."
        );
    }

    private PayrollPeriod getPeriod(UUID periodId) {

        return periodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll period not found: " + periodId
                ));
    }
}