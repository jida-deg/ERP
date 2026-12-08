
package com.erp.hrm.payroll.repository;

import com.erp.hrm.payroll.entity.PayrollItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PayrollItemRepository
        extends JpaRepository<PayrollItem, UUID> {

    List<PayrollItem> findByPayrollRecordId(UUID payrollRecordId);

    List<PayrollItem> findByPayrollRecordIdAndComponentType(
            UUID payrollRecordId,
            com.erp.hrm.payroll.entity.ComponentType componentType
    );
}
