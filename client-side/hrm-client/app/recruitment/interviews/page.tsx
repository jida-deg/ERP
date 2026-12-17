"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import {
  getVacancies,
  getApplicationsByVacancy,
  getInterviewsByApplication,
} from "@/api-gateway/recruitment.api";

import type {
  JobVacancyResponse,
  JobApplicationResponse,
  InterviewResponse,
} from "@/api-gateway/recruitment.types";

import styles from "../RecruitmentList.module.css";

export default function InterviewsPage() {
  const [interviews, setInterviews] = useState<InterviewResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadInterviews() {
      try {
        const vacancies: JobVacancyResponse[] = await getVacancies();

        const applicationGroups = await Promise.all(
          vacancies.map((vacancy) =>
            getApplicationsByVacancy(vacancy.id)
          )
        );

        const applications: JobApplicationResponse[] =
          applicationGroups.flat();

        const interviewGroups = await Promise.all(
          applications.map((application) =>
            getInterviewsByApplication(application.id)
          )
        );

        setInterviews(interviewGroups.flat());
      } catch {
        setError("Failed to load interviews.");
      } finally {
        setLoading(false);
      }
    }

    loadInterviews();
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Interviews</h1>
          <p>Manage candidate interview schedules and results.</p>
        </div>

        <Link
          href="/recruitment/interviews/new"
          className={styles.button}
        >
          Schedule Interview
        </Link>
      </div>

      {loading && (
        <p className={styles.message} role="status">
          Loading interviews...
        </p>
      )}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && interviews.length === 0 && (
        <p className={styles.message}>No interviews found.</p>
      )}

      {!loading && !error && interviews.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Candidate</th>
                <th>Vacancy</th>
                <th>Interview Date</th>
                <th>Interview Type</th>
                <th>Status</th>
                <th>Score</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {interviews.map((interview) => (
                <tr key={interview.id}>
                  <td>{interview.candidateName}</td>
                  <td>{interview.vacancyTitle}</td>
                  <td>
                    {new Date(
                      interview.interviewDate
                    ).toLocaleString()}
                  </td>
                  <td>{interview.interviewType}</td>
                  <td>
                    <span
                      className={styles.status}
                      data-status={interview.status.toLowerCase()}
                    >
                      {interview.status}
                    </span>
                  </td>
                  <td>{interview.score ?? "Not evaluated"}</td>
                  <td>
                    <Link
                      href={`/recruitment/interviews/${interview.id}`}
                      className={styles.actionLink}
                    >
                      View Details
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}