package com.erp.hrm.recruitment.repositories;

import com.erp.hrm.recruitment.entity.Interview;
import com.erp.hrm.recruitment.entity.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface InterviewRepository
        extends JpaRepository<Interview, UUID> {

    List<Interview> findByApplicationId(UUID applicationId);

    List<Interview> findByInterviewerId(UUID interviewerId);

    List<Interview> findByStatus(InterviewStatus status);

    List<Interview> findByInterviewDateBetween(
            LocalDateTime start,
            LocalDateTime end
    );
}