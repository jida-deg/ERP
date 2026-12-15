"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";

import {
  getVacancies,
  getApplicationsByVacancy,
  scheduleInterview,
} from "@/api-gateway/recruitment.api";

import type {
  JobVacancyResponse,
  JobApplicationResponse,
  InterviewRequest,
} from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function NewInterviewPage() {
  const router = useRouter();

  const [applications, setApplications] = useState<
    JobApplicationResponse[]
  >([]);

  const [form, setForm] = useState<InterviewRequest>({
    applicationId: "",
    interviewDate: "",
    interviewType: "",
    location: "",
    interviewerId: "",
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadApplications() {
      try {
        const vacancies: JobVacancyResponse[] = await getVacancies();

        const applicationGroups = await Promise.all(
          vacancies.map((vacancy) =>
            getApplicationsByVacancy(vacancy.id)
          )
        );

        setApplications(applicationGroups.flat());
      } catch {
        setError("Failed to load job applications.");
      } finally {
        setLoading(false);
      }
    }

    loadApplications();
  }, []);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement
    >
  ) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSaving(true);
      setError("");

      await scheduleInterview(form);

      router.push("/recruitment/interviews");
    } catch {
      setError("Failed to schedule interview.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading applications...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Schedule Interview</h1>
          <p>Create an interview appointment for a candidate.</p>
        </div>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="applicationId">Job Application</label>

          <select
            id="applicationId"
            name="applicationId"
            value={form.applicationId}
            onChange={handleChange}
            required
          >
            <option value="">Select Application</option>

            {applications.map((application) => (
              <option key={application.id} value={application.id}>
                {application.candidateName} - {application.vacancyTitle}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="interviewDate">Interview Date and Time</label>

          <input
            id="interviewDate"
            name="interviewDate"
            type="datetime-local"
            value={form.interviewDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="interviewType">Interview Type</label>

          <select
            id="interviewType"
            name="interviewType"
            value={form.interviewType}
            onChange={handleChange}
            required
          >
            <option value="">Select Interview Type</option>
            <option value="TECHNICAL">Technical</option>
            <option value="HR">HR</option>
            <option value="BEHAVIORAL">Behavioral</option>
            <option value="PANEL">Panel</option>
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="location">Location</label>

          <input
            id="location"
            name="location"
            value={form.location ?? ""}
            onChange={handleChange}
            maxLength={255}
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="interviewerId">Interviewer ID</label>

          <input
            id="interviewerId"
            name="interviewerId"
            value={form.interviewerId}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.actions}>
          <button
            type="button"
            onClick={() => router.back()}
          >
            Cancel
          </button>

          <button type="submit" disabled={saving}>
            {saving ? "Scheduling..." : "Schedule Interview"}
          </button>
        </div>
      </form>
    </div>
  );
}