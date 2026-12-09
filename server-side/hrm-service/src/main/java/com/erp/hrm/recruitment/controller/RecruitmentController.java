package com.erp.hrm.recruitment.controller;

import com.erp.hrm.recruitment.dto.*;
import com.erp.hrm.recruitment.service.RecruitmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    // =========================
    // Job Vacancies
    // =========================

    @PostMapping("/vacancies")
    public ResponseEntity<JobVacancyResponse> createVacancy(
            @Valid @RequestBody JobVacancyRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruitmentService.createVacancy(request));
    }

    @GetMapping("/vacancies/{id}")
    public ResponseEntity<JobVacancyResponse> getVacancyById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(recruitmentService.getVacancyById(id));
    }

    @GetMapping("/vacancies")
    public ResponseEntity<List<JobVacancyResponse>> getAllVacancies() {

        return ResponseEntity.ok(recruitmentService.getAllVacancies());
    }

    @PutMapping("/vacancies/{id}")
    public ResponseEntity<JobVacancyResponse> updateVacancy(
            @PathVariable UUID id,
            @Valid @RequestBody JobVacancyRequest request) {

        return ResponseEntity.ok(
                recruitmentService.updateVacancy(id, request));
    }

    @PatchMapping("/vacancies/{id}/publish")
    public ResponseEntity<Void> publishVacancy(@PathVariable UUID id) {

        recruitmentService.publishVacancy(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/vacancies/{id}/close")
    public ResponseEntity<Void> closeVacancy(@PathVariable UUID id) {

        recruitmentService.closeVacancy(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/vacancies/{id}/cancel")
    public ResponseEntity<Void> cancelVacancy(@PathVariable UUID id) {

        recruitmentService.cancelVacancy(id);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // Candidates
    // =========================

    @PostMapping("/candidates")
    public ResponseEntity<CandidateResponse> registerCandidate(
            @Valid @RequestBody CandidateRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruitmentService.registerCandidate(request));
    }

    @GetMapping("/candidates/{id}")
    public ResponseEntity<CandidateResponse> getCandidateById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(recruitmentService.getCandidateById(id));
    }

    @GetMapping("/candidates")
    public ResponseEntity<List<CandidateResponse>> getAllCandidates() {

        return ResponseEntity.ok(recruitmentService.getAllCandidates());
    }

    // =========================
    // Job Applications
    // =========================

    @PostMapping("/applications")
    public ResponseEntity<JobApplicationResponse> applyForVacancy(
            @Valid @RequestBody JobApplicationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruitmentService.applyForVacancy(request));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<JobApplicationResponse> getApplicationById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(recruitmentService.getApplicationById(id));
    }

    @GetMapping("/vacancies/{vacancyId}/applications")
    public ResponseEntity<List<JobApplicationResponse>> getApplicationsByVacancy(
            @PathVariable UUID vacancyId) {

        return ResponseEntity.ok(
                recruitmentService.getApplicationsByVacancy(vacancyId));
    }

    @GetMapping("/candidates/{candidateId}/applications")
    public ResponseEntity<List<JobApplicationResponse>> getApplicationsByCandidate(
            @PathVariable UUID candidateId) {

        return ResponseEntity.ok(
                recruitmentService.getApplicationsByCandidate(candidateId));
    }

    @PatchMapping("/applications/{id}/status")
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            @PathVariable UUID id,
            @RequestParam String status) {

        return ResponseEntity.ok(
                recruitmentService.updateApplicationStatus(id, status));
    }

    // =========================
    // Interviews
    // =========================

    @PostMapping("/interviews")
    public ResponseEntity<InterviewResponse> scheduleInterview(
            @Valid @RequestBody InterviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruitmentService.scheduleInterview(request));
    }

    @GetMapping("/interviews/{id}")
    public ResponseEntity<InterviewResponse> getInterviewById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(recruitmentService.getInterviewById(id));
    }

    @GetMapping("/applications/{applicationId}/interviews")
    public ResponseEntity<List<InterviewResponse>> getInterviewsByApplication(
            @PathVariable UUID applicationId) {

        return ResponseEntity.ok(
                recruitmentService.getInterviewsByApplication(applicationId));
    }

    @PatchMapping("/interviews/{id}/complete")
    public ResponseEntity<InterviewResponse> completeInterview(
            @PathVariable UUID id,
            @RequestParam BigDecimal score,
            @RequestParam(required = false) String feedback) {

        return ResponseEntity.ok(
                recruitmentService.completeInterview(id, score, feedback));
    }

    @PatchMapping("/interviews/{id}/cancel")
    public ResponseEntity<Void> cancelInterview(@PathVariable UUID id) {

        recruitmentService.cancelInterview(id);
        return ResponseEntity.noContent().build();
    }
}