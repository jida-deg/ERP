package com.erp.hrm.recruitment.repositories;

import com.erp.hrm.recruitment.entity.JobVacancy;
import com.erp.hrm.recruitment.entity.VacancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobVacancyRepository
        extends JpaRepository<JobVacancy, UUID>,
                JpaSpecificationExecutor<JobVacancy> {

    Optional<JobVacancy> findByVacancyCode(String vacancyCode);

    boolean existsByVacancyCode(String vacancyCode);

    List<JobVacancy> findByStatus(VacancyStatus status);

    List<JobVacancy> findByDepartmentId(UUID departmentId);

    List<JobVacancy> findByPositionId(UUID positionId);
}