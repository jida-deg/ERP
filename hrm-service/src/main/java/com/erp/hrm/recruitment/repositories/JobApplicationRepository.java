package com.erp.hrm.recruitment.repositories;

import com.erp.hrm.recruitment.entity.JobApplication;
import com.erp.hrm.recruitment.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, UUID>,
                JpaSpecificationExecutor<JobApplication> {

    List<JobApplication> findByCandidateId(UUID candidateId);

    List<JobApplication> findByVacancyId(UUID vacancyId);

    List<JobApplication> findByStatus(ApplicationStatus status);

    boolean existsByCandidateIdAndVacancyId(
            UUID candidateId,
            UUID vacancyId
    );

    long countByVacancyId(UUID vacancyId);
}