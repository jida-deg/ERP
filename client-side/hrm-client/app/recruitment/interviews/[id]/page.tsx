"use client";

import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";

import {
  getInterviewById,
  completeInterview,
  cancelInterview,
} from "@/api-gateway/recruitment.api";

import type { InterviewResponse } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function InterviewDetailsPage() {
  const params = useParams();
  const router = useRouter();

  const id = params.id as string;

  const [interview, setInterview] =
    useState<InterviewResponse | null>(null);

  const [score, setScore] = useState("");
  const [feedback, setFeedback] = useState("");

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadInterview() {
      try {
        const data = await getInterviewById(id);
        setInterview(data);
      } catch {
        setError("Failed to load interview details.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadInterview();
    }
  }, [id]);

  async function handleComplete() {
    if (!score || !feedback.trim()) {
      setError("Score and feedback are required.");
      return;
    }

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      const updated = await completeInterview(
        id,
        Number(score),
        feedback
      );

      setInterview(updated);
      setSuccess("Interview completed successfully.");
    } catch {
      setError("Failed to complete interview.");
    } finally {
      setSaving(false);
    }
  }

  async function handleCancel() {
    const confirmed = window.confirm(
      "Are you sure you want to cancel this interview?"
    );

    if (!confirmed) return;

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      await cancelInterview(id);

      setInterview((previous) =>
        previous
          ? { ...previous, status: "CANCELLED" }
          : previous
      );

      setSuccess("Interview cancelled successfully.");
    } catch {
      setError("Failed to cancel interview.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading interview...</p>;
  }

  if (!interview) {
    return <p>{error || "Interview not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Interview Details</h1>
          <p>View and manage candidate interview information.</p>
        </div>

        <button type="button" onClick={() => router.back()}>
          Back
        </button>
      </div>

      {error && <p className={styles.error}>{error}</p>}
      {success && <p>{success}</p>}

      <div className={styles.details}>
        <h2>{interview.candidateName}</h2>

        <div className={styles.detailGrid}>
          <div>
            <strong>Vacancy</strong>
            <p>{interview.vacancyTitle}</p>
          </div>

          <div>
            <strong>Interview Date</strong>
            <p>
              {new Date(interview.interviewDate).toLocaleString()}
            </p>
          </div>

          <div>
            <strong>Interview Type</strong>
            <p>{interview.interviewType}</p>
          </div>

          <div>
            <strong>Location</strong>
            <p>{interview.location || "Not specified"}</p>
          </div>

          <div>
            <strong>Interviewer ID</strong>
            <p>{interview.interviewerId}</p>
          </div>

          <div>
            <strong>Status</strong>
            <p>{interview.status}</p>
          </div>

          <div>
            <strong>Score</strong>
            <p>{interview.score ?? "Not evaluated"}</p>
          </div>

          <div className={styles.fullWidth}>
            <strong>Feedback</strong>
            <p>{interview.feedback || "No feedback provided."}</p>
          </div>
        </div>

        {interview.status !== "COMPLETED" &&
          interview.status !== "CANCELLED" && (
            <>
              <hr />

              <h3>Complete Interview</h3>

              <div className={styles.formGroup}>
                <label htmlFor="score">Interview Score</label>

                <input
                  id="score"
                  type="number"
                  min="0"
                  value={score}
                  onChange={(event) => setScore(event.target.value)}
                  required
                />
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="feedback">Feedback</label>

                <textarea
                  id="feedback"
                  rows={4}
                  value={feedback}
                  onChange={(event) => setFeedback(event.target.value)}
                  required
                />
              </div>

              <div className={styles.actions}>
                <button
                  type="button"
                  onClick={handleCancel}
                  disabled={saving}
                >
                  Cancel Interview
                </button>

                <button
                  type="button"
                  onClick={handleComplete}
                  disabled={saving}
                >
                  {saving ? "Saving..." : "Complete Interview"}
                </button>
              </div>
            </>
          )}
      </div>
    </div>
  );
}