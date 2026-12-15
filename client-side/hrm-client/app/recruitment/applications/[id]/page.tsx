"use client";

import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";

import {
  getApplicationById,
  updateApplicationStatus,
} from "@/api-gateway/recruitment.api";

import type { JobApplicationResponse } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

const applicationStatuses = [
  "SUBMITTED",
  "UNDER_REVIEW",
  "SHORTLISTED",
  "REJECTED",
  "ACCEPTED",
  "WITHDRAWN",
];

export default function ApplicationDetailsPage() {
  const params = useParams();
  const router = useRouter();

  const id = params.id as string;

  const [application, setApplication] =
    useState<JobApplicationResponse | null>(null);

  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadApplication() {
      try {
        const data = await getApplicationById(id);

        setApplication(data);
        setStatus(data.status);
      } catch {
        setError("Failed to load application.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadApplication();
    }
  }, [id]);

  async function handleStatusUpdate() {
    if (!application || !status) return;

    try {
      setSaving(true);
      setError("");

      const updated = await updateApplicationStatus(id, status);

      setApplication(updated);
      setStatus(updated.status);
    } catch {
      setError("Failed to update application status.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) return <p>Loading application...</p>;

  if (!application) {
    return <p>{error || "Application not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Application Details</h1>
          <p>Review candidate application information.</p>
        </div>

        <button type="button" onClick={() => router.back()}>
          Back
        </button>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.details}>
        <h2>{application.candidateName}</h2>

        <div className={styles.detailGrid}>
          <div>
            <strong>Candidate Email</strong>
            <p>{application.candidateEmail}</p>
          </div>

          <div>
            <strong>Vacancy</strong>
            <p>{application.vacancyTitle}</p>
          </div>

          <div>
            <strong>Vacancy Code</strong>
            <p>{application.vacancyCode}</p>
          </div>

          <div>
            <strong>Application Date</strong>
            <p>
              {new Date(
                application.applicationDate
              ).toLocaleDateString()}
            </p>
          </div>

          <div>
            <strong>Expected Salary</strong>
            <p>{application.expectedSalary ?? "Not specified"}</p>
          </div>

          <div>
            <strong>Reviewed By</strong>
            <p>{application.reviewedBy || "Not reviewed"}</p>
          </div>

          <div className={styles.fullWidth}>
            <strong>Notes</strong>
            <p>{application.notes || "No notes provided."}</p>
          </div>

          <div>
            <strong>Current Status</strong>
            <p>{application.status}</p>
          </div>

          <div>
            <strong>Last Updated</strong>
            <p>
              {new Date(application.updatedAt).toLocaleString()}
            </p>
          </div>
        </div>

        <hr />

        <h3>Update Application Status</h3>

        <div className={styles.formGroup}>
          <label htmlFor="status">Application Status</label>

          <select
            id="status"
            value={status}
            onChange={(event) => setStatus(event.target.value)}
          >
            {applicationStatuses.map((item) => (
              <option key={item} value={item}>
                {item.replaceAll("_", " ")}
              </option>
            ))}
          </select>
        </div>

        <button
          type="button"
          onClick={handleStatusUpdate}
          disabled={saving || status === application.status}
        >
          {saving ? "Updating..." : "Update Status"}
        </button>
      </div>
    </div>
  );
}