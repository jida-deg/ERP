package com.erp.hrm.recruitment.service;

import com.erp.hrm.common.exception.DuplicateResourceException;
import com.erp.hrm.common.exception.ResourceNotFoundException;
import com.erp.hrm.recruitment.dto.*;
import com.erp.hrm.recruitment.entity.*;
import com.erp.hrm.recruitment.mapper.RecruitmentMapper;
import com.erp.hrm.recruitment.producer.RecruitmentEventProducer;
import com.erp.hrm.recruitment.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RecruitmentServiceImpl implements RecruitmentService {

    private final JobVacancyRepository vacancyRepository;
    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final RecruitmentMapper mapper;
    private final RecruitmentEventProducer eventProducer;

    // =========================
    // Job Vacancies
    // =========================

    @Override
    public JobVacancyResponse createVacancy(JobVacancyRequest request) {
        if (vacancyRepository.existsByVacancyCode(request.vacancyCode())) {
            throw new DuplicateResourceException("Vacancy code already exists");
        }

        validateSalaryRange(request.minimumSalary(), request.maximumSalary());

        JobVacancy vacancy = mapper.toEntity(request);
        return mapper.toResponse(vacancyRepository.save(vacancy));
    }

    @Override
    @Transactional(readOnly = true)
    public JobVacancyResponse getVacancyById(UUID id) {
        return mapper.toResponse(findVacancy(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobVacancyResponse> getAllVacancies() {
        return vacancyRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public JobVacancyResponse updateVacancy(UUID id, JobVacancyRequest request) {
        JobVacancy vacancy = findVacancy(id);

        if (!vacancy.getVacancyCode().equals(request.vacancyCode())
                && vacancyRepository.existsByVacancyCode(request.vacancyCode())) {
            throw new DuplicateResourceException("Vacancy code already exists");
        }

        if (vacancy.getStatus() != VacancyStatus.DRAFT) {
            throw new IllegalStateException("Only draft vacancies can be updated");
        }

        validateSalaryRange(request.minimumSalary(), request.maximumSalary());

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

        return mapper.toResponse(vacancyRepository.save(vacancy));
    }

    @Override
    public void publishVacancy(UUID id) {
        JobVacancy vacancy = findVacancy(id);

        if (vacancy.getStatus() != VacancyStatus.DRAFT) {
            throw new IllegalStateException("Only draft vacancies can be published");
        }

        if (vacancy.getApplicationDeadline().isBefore(java.time.LocalDate.now())) {
            throw new IllegalStateException("Application deadline has passed");
        }

        vacancy.setStatus(VacancyStatus.PUBLISHED);
        JobVacancy publishedVacancy = vacancyRepository.save(vacancy);
        eventProducer.publishVacancyPublished(publishedVacancy);
    }

    @Override
    public void closeVacancy(UUID id) {
        JobVacancy vacancy = findVacancy(id);

        if (vacancy.getStatus() != VacancyStatus.PUBLISHED) {
            throw new IllegalStateException("Only published vacancies can be closed");
        }

        vacancy.setStatus(VacancyStatus.CLOSED);
        vacancyRepository.save(vacancy);
    }

    @Override
    public void cancelVacancy(UUID id) {
        JobVacancy vacancy = findVacancy(id);

        if (vacancy.getStatus() == VacancyStatus.FILLED
                || vacancy.getStatus() == VacancyStatus.CANCELLED) {
            throw new IllegalStateException("Vacancy cannot be cancelled");
        }

        vacancy.setStatus(VacancyStatus.CANCELLED);
        vacancyRepository.save(vacancy);
    }

    // =========================
    // Candidates
    // =========================

    @Override
    public CandidateResponse registerCandidate(CandidateRequest request) {
        if (candidateRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Candidate email already exists");
        }

        Candidate candidate = mapper.toEntity(request);
        return mapper.toResponse(candidateRepository.save(candidate));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(UUID id) {
        return mapper.toResponse(findCandidate(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateResponse> getAllCandidates() {
        return candidateRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // =========================
    // Job Applications
    // =========================

    @Override
    public JobApplicationResponse applyForVacancy(JobApplicationRequest request) {
        Candidate candidate = findCandidate(request.candidateId());
        JobVacancy vacancy = findVacancy(request.vacancyId());

        if (vacancy.getStatus() != VacancyStatus.PUBLISHED) {
            throw new IllegalStateException("Applications are accepted only for published vacancies");
        }

        if (vacancy.getApplicationDeadline().isBefore(java.time.LocalDate.now())) {
            throw new IllegalStateException("Application deadline has passed");
        }

        if (applicationRepository.existsByCandidateIdAndVacancyId(
                candidate.getId(), vacancy.getId())) {
            throw new DuplicateResourceException("Candidate has already applied for this vacancy");
        }

        JobApplication application = mapper.toEntity(request, candidate, vacancy);
        JobApplication savedApplication = applicationRepository.save(application);
        eventProducer.publishApplicationSubmitted(savedApplication);
        return mapper.toResponse(savedApplication);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationResponse getApplicationById(UUID id) {
        return mapper.toResponse(findApplication(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicationsByVacancy(UUID vacancyId) {
        findVacancy(vacancyId);

        return applicationRepository.findByVacancyId(vacancyId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getApplicationsByCandidate(UUID candidateId) {
        findCandidate(candidateId);

        return applicationRepository.findByCandidateId(candidateId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public JobApplicationResponse updateApplicationStatus(UUID applicationId, String status) {
        JobApplication application = findApplication(applicationId);
        ApplicationStatus previousStatus = application.getStatus();
        ApplicationStatus newStatus;

        try {
            newStatus = ApplicationStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Invalid application status: " + status);
        }

        if (application.getStatus() == ApplicationStatus.HIRED
                || application.getStatus() == ApplicationStatus.REJECTED
                || application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalStateException("Finalized applications cannot be changed");
        }

        application.setStatus(newStatus);
        application.setReviewedAt(LocalDateTime.now());

        JobApplication updatedApplication = applicationRepository.save(application);
        if (previousStatus != newStatus) {
            eventProducer.publishApplicationStatusChanged(updatedApplication, previousStatus);
        }
        return mapper.toResponse(updatedApplication);
    }

    // =========================
    // Interviews
    // =========================

    @Override
    public InterviewResponse scheduleInterview(InterviewRequest request) {
        JobApplication application = findApplication(request.applicationId());

        if (application.getStatus() == ApplicationStatus.REJECTED
                || application.getStatus() == ApplicationStatus.WITHDRAWN
                || application.getStatus() == ApplicationStatus.HIRED) {
            throw new IllegalStateException("Cannot schedule an interview for this application");
        }

        Interview interview = mapper.toEntity(request, application);
        Interview savedInterview = interviewRepository.save(interview);
        eventProducer.publishInterviewScheduled(savedInterview);
        return mapper.toResponse(savedInterview);
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewResponse getInterviewById(UUID id) {
        return mapper.toResponse(findInterview(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByApplication(UUID applicationId) {
        findApplication(applicationId);

        return interviewRepository.findByApplicationId(applicationId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public InterviewResponse completeInterview(
            UUID interviewId,
            BigDecimal score,
            String feedback
    ) {
        Interview interview = findInterview(interviewId);

        if (interview.getStatus() != InterviewStatus.SCHEDULED
                && interview.getStatus() != InterviewStatus.RESCHEDULED) {
            throw new IllegalStateException("Only scheduled interviews can be completed");
        }

        if (score == null || score.compareTo(BigDecimal.ZERO) < 0
                || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Interview score must be between 0 and 100");
        }

        interview.setScore(score);
        interview.setFeedback(feedback);
        interview.setStatus(InterviewStatus.COMPLETED);

        return mapper.toResponse(interviewRepository.save(interview));
    }

    @Override
    public void cancelInterview(UUID interviewId) {
        Interview interview = findInterview(interviewId);

        if (interview.getStatus() == InterviewStatus.COMPLETED
                || interview.getStatus() == InterviewStatus.CANCELLED) {
            throw new IllegalStateException("Interview cannot be cancelled");
        }

        interview.setStatus(InterviewStatus.CANCELLED);
        interviewRepository.save(interview);
    }

    // =========================
    // Helper Methods
    // =========================

    private JobVacancy findVacancy(UUID id) {
        return vacancyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job vacancy not found: " + id));
    }

    private Candidate findCandidate(UUID id) {
        return candidateRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate not found: " + id));
    }

    private JobApplication findApplication(UUID id) {
        return applicationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job application not found: " + id));
    }

    private Interview findInterview(UUID id) {
        return interviewRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Interview not found: " + id));
    }

    private void validateSalaryRange(BigDecimal minimum, BigDecimal maximum) {
        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
            throw new IllegalArgumentException(
                    "Minimum salary cannot be greater than maximum salary"
            );
        }
    }
}