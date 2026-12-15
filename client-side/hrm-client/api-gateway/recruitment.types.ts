import type { EmploymentType } from "./employment.types";

export interface JobVacancyRequest {
  vacancyCode: string;
  title: string;
  description: string;
  departmentId: string;
  positionId?: string | null;
  employmentType: EmploymentType;
  location: string;
  numberOfPositions: number;
  minimumSalary?: number | null;
  maximumSalary?: number | null;
  currency: string;
  applicationDeadline: string;
}

export interface JobVacancyResponse {
  id: string;
  vacancyCode: string;
  title: string;
  description: string;
  departmentId: string;
  positionId: string | null;
  employmentType: EmploymentType;
  location: string;
  numberOfPositions: number;
  minimumSalary: number | null;
  maximumSalary: number | null;
  currency: string;
  applicationDeadline: string;
  status: string;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface CandidateRequest {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber?: string;
  address?: string;
  resumeUrl?: string;
  coverLetter?: string;
}

export interface CandidateResponse {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string | null;
  address: string | null;
  resumeUrl: string | null;
  coverLetter: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface JobApplicationRequest {
  candidateId: string;
  vacancyId: string;
  expectedSalary?: number | null;
  notes?: string;
}

export interface JobApplicationResponse {
  id: string;
  candidateId: string;
  candidateName: string;
  candidateEmail: string;
  vacancyId: string;
  vacancyTitle: string;
  vacancyCode: string;
  applicationDate: string;
  status: string;
  expectedSalary: number | null;
  notes: string | null;
  reviewedBy: string | null;
  reviewedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface InterviewRequest {
  applicationId: string;
  interviewDate: string;
  interviewType: string;
  location?: string;
  interviewerId: string;
}

export interface InterviewResponse {
  id: string;
  applicationId: string;
  candidateName: string;
  vacancyTitle: string;
  interviewDate: string;
  interviewType: string;
  location: string | null;
  interviewerId: string;
  status: string;
  score: number | null;
  feedback: string | null;
  createdAt: string;
  updatedAt: string;
}