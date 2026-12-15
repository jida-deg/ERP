import apiClient from "./axios";

import type {
  JobVacancyRequest,
  JobVacancyResponse,
  CandidateRequest,
  CandidateResponse,
  JobApplicationRequest,
  JobApplicationResponse,
  InterviewRequest,
  InterviewResponse,
} from "./recruitment.types";

// =========================
// Job Vacancies
// =========================

export async function getVacancies(): Promise<JobVacancyResponse[]> {
  const response = await apiClient.get("/recruitment/vacancies");
  return response.data;
}

export async function getVacancyById(
  id: string
): Promise<JobVacancyResponse> {
  const response = await apiClient.get(`/recruitment/vacancies/${id}`);
  return response.data;
}

export async function createVacancy(
  data: JobVacancyRequest
): Promise<JobVacancyResponse> {
  const response = await apiClient.post("/recruitment/vacancies", data);
  return response.data;
}

export async function updateVacancy(
  id: string,
  data: JobVacancyRequest
): Promise<JobVacancyResponse> {
  const response = await apiClient.put(`/recruitment/vacancies/${id}`, data);
  return response.data;
}

export async function publishVacancy(id: string): Promise<void> {
  await apiClient.patch(`/recruitment/vacancies/${id}/publish`);
}

export async function closeVacancy(id: string): Promise<void> {
  await apiClient.patch(`/recruitment/vacancies/${id}/close`);
}

export async function cancelVacancy(id: string): Promise<void> {
  await apiClient.patch(`/recruitment/vacancies/${id}/cancel`);
}

// =========================
// Candidates
// =========================

export async function getCandidates(): Promise<CandidateResponse[]> {
  const response = await apiClient.get("/recruitment/candidates");
  return response.data;
}

export async function getCandidateById(
  id: string
): Promise<CandidateResponse> {
  const response = await apiClient.get(`/recruitment/candidates/${id}`);
  return response.data;
}

export async function registerCandidate(
  data: CandidateRequest
): Promise<CandidateResponse> {
  const response = await apiClient.post("/recruitment/candidates", data);
  return response.data;
}

// =========================
// Job Applications
// =========================

export async function applyForVacancy(
  data: JobApplicationRequest
): Promise<JobApplicationResponse> {
  const response = await apiClient.post("/recruitment/applications", data);
  return response.data;
}

export async function getApplicationById(
  id: string
): Promise<JobApplicationResponse> {
  const response = await apiClient.get(`/recruitment/applications/${id}`);
  return response.data;
}

export async function getApplicationsByVacancy(
  vacancyId: string
): Promise<JobApplicationResponse[]> {
  const response = await apiClient.get(
    `/recruitment/vacancies/${vacancyId}/applications`
  );
  return response.data;
}

export async function getApplicationsByCandidate(
  candidateId: string
): Promise<JobApplicationResponse[]> {
  const response = await apiClient.get(
    `/recruitment/candidates/${candidateId}/applications`
  );
  return response.data;
}

export async function updateApplicationStatus(
  id: string,
  status: string
): Promise<JobApplicationResponse> {
  const response = await apiClient.patch(
    `/recruitment/applications/${id}/status`,
    null,
    { params: { status } }
  );

  return response.data;
}

// =========================
// Interviews
// =========================

export async function scheduleInterview(
  data: InterviewRequest
): Promise<InterviewResponse> {
  const response = await apiClient.post("/recruitment/interviews", data);
  return response.data;
}

export async function getInterviewById(
  id: string
): Promise<InterviewResponse> {
  const response = await apiClient.get(`/recruitment/interviews/${id}`);
  return response.data;
}

export async function getInterviewsByApplication(
  applicationId: string
): Promise<InterviewResponse[]> {
  const response = await apiClient.get(
    `/recruitment/applications/${applicationId}/interviews`
  );
  return response.data;
}

export async function completeInterview(
  id: string,
  score: number,
  feedback?: string
): Promise<InterviewResponse> {
  const response = await apiClient.patch(
    `/recruitment/interviews/${id}/complete`,
    null,
    {
      params: { score, feedback },
    }
  );

  return response.data;
}

export async function cancelInterview(id: string): Promise<void> {
  await apiClient.patch(`/recruitment/interviews/${id}/cancel`);
}