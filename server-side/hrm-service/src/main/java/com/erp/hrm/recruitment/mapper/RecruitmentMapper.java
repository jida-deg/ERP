package com.erp.hrm.recruitment.mapper;

import com.erp.hrm.recruitment.dto.*;
import com.erp.hrm.recruitment.entity.*;
import org.springframework.stereotype.Component;

@Component
public class RecruitmentMapper {

    // =========================
    // Job Vacancy
    // =========================

    public JobVacancy toEntity(JobVacancyRequest request) {
        JobVacancy vacancy = new JobVacancy();

        vacancy.setVacancyCode(request.vacancyCode());
        vacancy.setTitle(request.title());
        vacancy.setDescription(request.description());
        vacancy.setDepartmentId(request.departmentId());
        vacancy.setPositionId(request.positionId());
        vacancy.setEmploymentType(request.employmentType());
        vacancy.setLocation(request.location());
        vacancy.setNumberOfPositions(request.numberOfPositions());
        vacancy.setMinimumSalary(request.minimumSalary());
        vacancy.setMaximumSalary(request.maximumSalary());
        vacancy.setCurrency(request.currency());
        vacancy.setApplicationDeadline(request.applicationDeadline());

        vacancy.setStatus(VacancyStatus.DRAFT);

        return vacancy;
    }

    public JobVacancyResponse toResponse(JobVacancy vacancy) {
        return new JobVacancyResponse(
                vacancy.getId(),
                vacancy.getVacancyCode(),
                vacancy.getTitle(),
                vacancy.getDescription(),
                vacancy.getDepartmentId(),
                vacancy.getPositionId(),
                vacancy.getEmploymentType(),
                vacancy.getLocation(),
                vacancy.getNumberOfPositions(),
                vacancy.getMinimumSalary(),
                vacancy.getMaximumSalary(),
                vacancy.getCurrency(),
                vacancy.getApplicationDeadline(),
                vacancy.getStatus(),
                vacancy.getCreatedBy(),
                vacancy.getCreatedAt(),
                vacancy.getUpdatedAt()
        );
    }


    // =========================
    // Candidate
    // =========================

    public Candidate toEntity(CandidateRequest request) {
        Candidate candidate = new Candidate();

        candidate.setFirstName(request.firstName());
        candidate.setLastName(request.lastName());
        candidate.setEmail(request.email());
        candidate.setPhoneNumber(request.phoneNumber());
        candidate.setAddress(request.address());
        candidate.setResumeUrl(request.resumeUrl());
        candidate.setCoverLetter(request.coverLetter());

        return candidate;
    }

    public CandidateResponse toResponse(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getEmail(),
                candidate.getPhoneNumber(),
                candidate.getAddress(),
                candidate.getResumeUrl(),
                candidate.getCoverLetter(),
                candidate.getCreatedAt(),
                candidate.getUpdatedAt()
        );
    }

    // =========================
    // Job Application
    // =========================

    public JobApplication toEntity(
            JobApplicationRequest request,
            Candidate candidate,
            JobVacancy vacancy
    ) {
        JobApplication application = new JobApplication();

        application.setCandidate(candidate);
        application.setVacancy(vacancy);
        application.setApplicationDate(java.time.LocalDate.now());
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setExpectedSalary(request.expectedSalary());
        application.setNotes(request.notes());

        return application;
    }

    public JobApplicationResponse toResponse(JobApplication application) {
        Candidate candidate = application.getCandidate();
        JobVacancy vacancy = application.getVacancy();

        return new JobApplicationResponse(
                application.getId(),
                candidate.getId(),
                candidate.getFirstName() + " " + candidate.getLastName(),
                candidate.getEmail(),
                vacancy.getId(),
                vacancy.getTitle(),
                vacancy.getVacancyCode(),
                application.getApplicationDate(),
                application.getStatus(),
                application.getExpectedSalary(),
                application.getNotes(),
                application.getReviewedBy(),
                application.getReviewedAt(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }

    // =========================
    // Interview
    // =========================

    public Interview toEntity(
            InterviewRequest request,
            JobApplication application
    ) {
        Interview interview = new Interview();

        interview.setApplication(application);
        interview.setInterviewDate(request.interviewDate());
        interview.setInterviewType(request.interviewType());
        interview.setLocation(request.location());
        interview.setInterviewerId(request.interviewerId());
        interview.setStatus(InterviewStatus.SCHEDULED);

        return interview;
    }

    public InterviewResponse toResponse(Interview interview) {
        JobApplication application = interview.getApplication();
        Candidate candidate = application.getCandidate();
        JobVacancy vacancy = application.getVacancy();

        return new InterviewResponse(
                interview.getId(),
                application.getId(),
                candidate.getFirstName() + " " + candidate.getLastName(),
                vacancy.getTitle(),
                interview.getInterviewDate(),
                interview.getInterviewType(),
                interview.getLocation(),
                interview.getInterviewerId(),
                interview.getStatus(),
                interview.getScore(),
                interview.getFeedback(),
                interview.getCreatedAt(),
                interview.getUpdatedAt()
        );
    }
}