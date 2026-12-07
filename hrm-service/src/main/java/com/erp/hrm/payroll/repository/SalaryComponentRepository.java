package com.erp.hrm.payroll.repository;

import com.erp.hrm.payroll.entity.SalaryComponent;
import com.erp.hrm.payroll.entity.ComponentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SalaryComponentRepository
        extends JpaRepository<SalaryComponent, UUID> {

    List<SalaryComponent> findBySalaryStructureId(UUID salaryStructureId);

    List<SalaryComponent> findBySalaryStructureIdAndActiveTrue(
            UUID salaryStructureId
    );

    List<SalaryComponent> findByComponentType(ComponentType componentType);

    boolean existsBySalaryStructureIdAndComponentNameIgnoreCase(
            UUID salaryStructureId,
            String componentName
    );

    List<SalaryComponent> findBySalaryStructureIdAndComponentNameIgnoreCase(
            UUID salaryStructureId,
            String componentName
    );
}