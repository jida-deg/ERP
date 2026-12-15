"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import {
  getVacancyById,
  publishVacancy,
  closeVacancy,
  cancelVacancy,
} from "@/api-gateway/recruitment.api";

import type { JobVacancyResponse } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function VacancyDetailsPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();

  const [vacancy, setVacancy] = useState<JobVacancyResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [error, setError] = useState("");

  async function loadVacancy() {
    try {
      setLoading(true);
      setError("");

      const data = await getVacancyById(params.id);
      setVacancy(data);
    } catch {
      setError("Failed to load vacancy details.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadVacancy();
  }, [params.id]);

  async function handleAction(action: "publish" | "close" | "cancel") {
    try {
      setActionLoading(true);
      setError("");

      if (action === "publish") {
        await publishVacancy(params.id);
      } else if (action === "close") {
        await closeVacancy(params.id);
      } else {
        await cancelVacancy(params.id);
      }

      await loadVacancy();
      router.refresh();
    } catch {
      setError(`Failed to ${action} vacancy.`);
    } finally {
      setActionLoading(false);
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading vacancy...</p>;
  }

  if (!vacancy) {
    return (
      <div className={styles.container}>
        <p className={styles.error}>
          {error || "Vacancy not found."}
        </p>
        <Link href="/recruitment/vacancies">Back to vacancies</Link>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>{vacancy.title}</h1>
          <p>{vacancy.vacancyCode}</p>
        </div>

        <Link
          href="/recruitment/vacancies"
          className={styles.actionLink}
        >
          Back to Vacancies
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.detailsCard}>
        <div className={styles.detailsHeader}>
          <h2>Vacancy Information</h2>

          <span className={styles.status}>
            {vacancy.status}
          </span>
        </div>

        <div className={styles.detailsGrid}>
          <div>
            <strong>Vacancy Code</strong>
            <p>{vacancy.vacancyCode}</p>
          </div>

          <div>
            <strong>Job Title</strong>
            <p>{vacancy.title}</p>
          </div>

          <div>
            <strong>Department ID</strong>
            <p>{vacancy.departmentId}</p>
          </div>

          <div>
            <strong>Position ID</strong>
            <p>{vacancy.positionId || "Not specified"}</p>
          </div>

          <div>
            <strong>Employment Type</strong>
            <p>{vacancy.employmentType}</p>
          </div>

          <div>
            <strong>Location</strong>
            <p>{vacancy.location}</p>
          </div>

          <div>
            <strong>Number of Positions</strong>
            <p>{vacancy.numberOfPositions}</p>
          </div>

          <div>
            <strong>Salary Range</strong>
            <p>
              {vacancy.minimumSalary ?? "Not specified"} -{" "}
              {vacancy.maximumSalary ?? "Not specified"}{" "}
              {vacancy.currency}
            </p>
          </div>

          <div>
            <strong>Application Deadline</strong>
            <p>{vacancy.applicationDeadline}</p>
          </div>

          <div>
            <strong>Created At</strong>
            <p>{new Date(vacancy.createdAt).toLocaleString()}</p>
          </div>
        </div>

        <div className={styles.description}>
          <strong>Job Description</strong>
          <p>{vacancy.description}</p>
        </div>

        <div className={styles.formActions}>
          <Link
            href={`/recruitment/vacancies/${vacancy.id}/edit`}
            className={styles.primaryButton}
          >
            Edit Vacancy
          </Link>

          {vacancy.status === "DRAFT" && (
            <button
              disabled={actionLoading}
              onClick={() => handleAction("publish")}
            >
              Publish
            </button>
          )}

          {vacancy.status === "PUBLISHED" && (
            <button
              disabled={actionLoading}
              onClick={() => handleAction("close")}
            >
              Close
            </button>
          )}

          {["DRAFT", "PUBLISHED"].includes(vacancy.status) && (
            <button
              disabled={actionLoading}
              onClick={() => handleAction("cancel")}
            >
              Cancel Vacancy
            </button>
          )}
        </div>
      </div>
    </div>
  );
}