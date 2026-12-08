package com.erp.hrm.recruitment.producer;

import com.erp.hrm.kafka.event.recruitment.*;
import com.erp.hrm.kafka.publisher.KafkaEventPublisher;
import com.erp.hrm.recruitment.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RecruitmentEventProducer {

    private final KafkaEventPublisher eventPublisher;

    // Vacancy published
    public void publishVacancyPublished(JobVacancy vacancy) {

        VacancyPublishedEvent event = new VacancyPublishedEvent(
                UUID.randomUUID(),
                vacancy.getId(),
                vacancy.getVacancyCode(),
                vacancy.getTitle(),
                vacancy.getDepartmentId(),
                vacancy.getApplicationDeadline(),
                Instant.now()
        );

        eventPublisher.publish(
                "hrm.recruitment.vacancy.published",
                vacancy.getId(),
                event
        );
    }

    // Application submitted
    public void publishApplicationSubmitted(JobApplication application) {

        JobApplicationSubmittedEvent event =
                new JobApplicationSubmittedEvent(
                        UUID.randomUUID(),
                        application.getId(),
                        application.getCandidate().getId(),
                        application.getVacancy().getId(),
                        application.getApplicationDate(),
                        Instant.now()
                );

        eventPublisher.publish(
                "hrm.recruitment.application.submitted",
                application.getId(),
                event
        );
    }

    // Application status changed
    public void publishApplicationStatusChanged(
            JobApplication application,
            ApplicationStatus previousStatus
    ) {

        ApplicationStatusChangedEvent event =
                new ApplicationStatusChangedEvent(
                        UUID.randomUUID(),
                        application.getId(),
                        application.getCandidate().getId(),
                        application.getVacancy().getId(),
                        previousStatus,
                        application.getStatus(),
                        Instant.now()
                );

        eventPublisher.publish(
                "hrm.recruitment.application.status-changed",
                application.getId(),
                event
        );
    }

    // Interview scheduled
    public void publishInterviewScheduled(Interview interview) {

        JobApplication application = interview.getApplication();

        InterviewScheduledEvent event = new InterviewScheduledEvent(
                UUID.randomUUID(),
                interview.getId(),
                application.getId(),
                application.getCandidate().getId(),
                application.getVacancy().getId(),
                interview.getInterviewerId(),
                interview.getInterviewDate(),
                interview.getInterviewType(),
                Instant.now()
        );

        eventPublisher.publish(
                "hrm.recruitment.interview.scheduled",
                interview.getId(),
                event
        );
    }
}