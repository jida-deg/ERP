package com.erp.hrm.recruitment.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CandidateResponse(

        UUID id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String address,
        String resumeUrl,
        String coverLetter,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}