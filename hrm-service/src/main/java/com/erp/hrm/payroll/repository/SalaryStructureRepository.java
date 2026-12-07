package com.erp.hrm.payroll.repository;

import com.erp.hrm.payroll.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalaryStructureRepository
        extends JpaRepository<SalaryStructure, UUID> {

    Optional<SalaryStructure> findByName(String name);

    boolean existsByName(String name);

    List<SalaryStructure> findByActiveTrue();
}