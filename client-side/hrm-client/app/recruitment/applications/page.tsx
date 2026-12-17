"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getVacancies } from "@/api-gateway/recruitment.api";
import type { JobVacancyResponse } from "@/api-gateway/recruitment.types";

import styles from "../RecruitmentList.module.css";

export default function ApplicationsPage() {
  const [vacancies, setVacancies] = useState<JobVacancyResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadVacancies() {
      try {
        const data = await getVacancies();
        setVacancies(data);
      } catch {
        setError("Failed to load vacancies.");
      } finally {
        setLoading(false);
      }
    }

    loadVacancies();
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Job Applications</h1>
          <p>Select a vacancy to view its applications.</p>
        </div>

        <Link
          href="/recruitment/applications/new"
          className={styles.button}
        >
          New Application
        </Link>
      </div>

      {loading && (
        <p className={styles.message} role="status">
          Loading vacancies...
        </p>
      )}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && vacancies.length === 0 && (
        <p className={styles.message}>No vacancies available.</p>
      )}

      {!loading && !error && vacancies.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Vacancy Code</th>
                <th>Title</th>
                <th>Employment Type</th>
                <th>Location</th>
                <th>Status</th>
                <th>Deadline</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {vacancies.map((vacancy) => (
                <tr key={vacancy.id}>
                  <td>{vacancy.vacancyCode}</td>
                  <td>{vacancy.title}</td>
                  <td>{vacancy.employmentType}</td>
                  <td>{vacancy.location}</td>
                  <td>
                    <span
                      className={styles.status}
                      data-status={vacancy.status.toLowerCase()}
                    >
                      {vacancy.status}
                    </span>
                  </td>
                  <td>{vacancy.applicationDeadline}</td>
                  <td>
                    <Link
                      href={`/recruitment/vacancies/${vacancy.id}/applications`}
                      className={styles.actionLink}
                    >
                      View Applications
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