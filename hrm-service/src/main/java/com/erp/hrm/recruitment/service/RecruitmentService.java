package com.erp.hrm.recruitment.service;

import com.erp.hrm.recruitment.dto.*;

import java.util.List;
import java.util.UUID;

public interface RecruitmentService {

    // Job Vacancies
    JobVacancyResponse createVacancy(JobVacancyRequest request);

    JobVacancyResponse getVacancyById(UUID id);

    List<JobVacancyResponse> getAllVacancies();

    JobVacancyResponse updateVacancy(UUID id, JobVacancyRequest request);

    void publishVacancy(UUID id);

    void closeVacancy(UUID id);

    void cancelVacancy(UUID id);


    // Candidates
    CandidateResponse registerCandidate(CandidateRequest request);

    CandidateResponse getCandidateById(UUID id);

    List<CandidateResponse> getAllCandidates();


    // Job Applications
    JobApplicationResponse applyForVacancy(JobApplicationRequest request);

    JobApplicationResponse getApplicationById(UUID id);

    List<JobApplicationResponse> getApplicationsByVacancy(UUID vacancyId);

    List<JobApplicationResponse> getApplicationsByCandidate(UUID candidateId);

    JobApplicationResponse updateApplicationStatus(
            UUID applicationId,
            String status
    );


    // Interviews
    InterviewResponse scheduleInterview(InterviewRequest request);

    InterviewResponse getInterviewById(UUID id);

    List<InterviewResponse> getInterviewsByApplication(UUID applicationId);

    InterviewResponse completeInterview(
            UUID interviewId,
            java.math.BigDecimal score,
            String feedback
    );

    void cancelInterview(UUID interviewId);
}