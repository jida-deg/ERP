"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import {
  getVacancies,
  publishVacancy,
  closeVacancy,
  cancelVacancy,
} from "@/api-gateway/recruitment.api";

import type { JobVacancyResponse } from "@/api-gateway/recruitment.types";

import styles from "./Recruitment.module.css";

export default function VacanciesPage() {
  const [vacancies, setVacancies] = useState<JobVacancyResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [actionLoading, setActionLoading] = useState<string | null>(null);

  async function loadVacancies() {
    try {
      setLoading(true);
      setError("");

      const data = await getVacancies();
      setVacancies(data);
    } catch {
      setError("Failed to load job vacancies.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadVacancies();
  }, []);

  async function handleAction(
    id: string,
    action: "publish" | "close" | "cancel"
  ) {
    try {
      setActionLoading(id);
      setError("");

      if (action === "publish") {
        await publishVacancy(id);
      } else if (action === "close") {
        await closeVacancy(id);
      } else {
        await cancelVacancy(id);
      }

      await loadVacancies();
    } catch {
      setError(`Failed to ${action} vacancy.`);
    } finally {
      setActionLoading(null);
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading vacancies...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Job Vacancies</h1>
          <p>Manage available job opportunities.</p>
        </div>

        <Link
          href="/recruitment/vacancies/new"
          className={styles.primaryButton}
        >
          Create Vacancy
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      {vacancies.length === 0 ? (
        <p className={styles.message}>No vacancies found.</p>
      ) : (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Code</th>
                <th>Job Title</th>
                <th>Employment Type</th>
                <th>Location</th>
                <th>Positions</th>
                <th>Deadline</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {vacancies.map((vacancy) => (
                <tr key={vacancy.id}>
                  <td>{vacancy.vacancyCode}</td>
                  <td>{vacancy.title}</td>
                  <td>{vacancy.employmentType}</td>
                  <td>{vacancy.location}</td>
                  <td>{vacancy.numberOfPositions}</td>
                  <td>{vacancy.applicationDeadline}</td>
                  <td>
                    <span
                      className={styles.status}
                      data-status={vacancy.status.toLowerCase()}
                    >
                      {vacancy.status}
                    </span>
                  </td>

                  <td>
                    <div className={styles.actions}>
                      <Link
                        href={`/recruitment/vacancies/${vacancy.id}`}
                        className={styles.actionLink}
                      >
                        View
                      </Link>

                      <Link
                        href={`/recruitment/vacancies/${vacancy.id}/edit`}
                        className={styles.actionLink}
                      >
                        Edit
                      </Link>

                      {vacancy.status === "DRAFT" && (
                        <button
                          className={styles.publishButton}
                          disabled={actionLoading === vacancy.id}
                          onClick={() =>
                            handleAction(vacancy.id, "publish")
                          }
                        >
                          Publish
                        </button>
                      )}

                      {vacancy.status === "PUBLISHED" && (
                        <button
                          className={styles.closeButton}
                          disabled={actionLoading === vacancy.id}
                          onClick={() =>
                            handleAction(vacancy.id, "close")
                          }
                        >
                          Close
                        </button>
                      )}

                      {["DRAFT", "PUBLISHED"].includes(vacancy.status) && (
                        <button
                          className={styles.cancelButton}
                          disabled={actionLoading === vacancy.id}
                          onClick={() =>
                            handleAction(vacancy.id, "cancel")
                          }
                        >
                          Cancel
                        </button>
                      )}
                    </div>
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