"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";

import {
  getCandidates,
  getVacancies,
  applyForVacancy,
} from "@/api-gateway/recruitment.api";

import type {
  CandidateResponse,
  JobVacancyResponse,
  JobApplicationRequest,
} from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function NewApplicationPage() {
  const router = useRouter();

  const [candidates, setCandidates] = useState<CandidateResponse[]>([]);
  const [vacancies, setVacancies] = useState<JobVacancyResponse[]>([]);

  const [form, setForm] = useState<JobApplicationRequest>({
    candidateId: "",
    vacancyId: "",
    expectedSalary: null,
    notes: "",
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        const [candidateData, vacancyData] = await Promise.all([
          getCandidates(),
          getVacancies(),
        ]);

        setCandidates(candidateData);
        setVacancies(vacancyData);
      } catch {
        setError("Failed to load candidates and vacancies.");
      } finally {
        setLoading(false);
      }
    }

    loadData();
  }, []);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]:
        name === "expectedSalary"
          ? value === ""
            ? null
            : Number(value)
          : value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSaving(true);
      setError("");

      await applyForVacancy(form);

      router.push("/recruitment/applications");
    } catch {
      setError("Failed to submit application.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) return <p>Loading form data...</p>;

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>New Job Application</h1>
          <p>Register a candidate for a job vacancy.</p>
        </div>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="candidateId">Candidate</label>

          <select
            id="candidateId"
            name="candidateId"
            value={form.candidateId}
            onChange={handleChange}
            required
          >
            <option value="">Select Candidate</option>

            {candidates.map((candidate) => (
              <option key={candidate.id} value={candidate.id}>
                {candidate.firstName} {candidate.lastName} - {candidate.email}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="vacancyId">Job Vacancy</label>

          <select
            id="vacancyId"
            name="vacancyId"
            value={form.vacancyId}
            onChange={handleChange}
            required
          >
            <option value="">Select Vacancy</option>

            {vacancies.map((vacancy) => (
              <option key={vacancy.id} value={vacancy.id}>
                {vacancy.vacancyCode} - {vacancy.title}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="expectedSalary">Expected Salary</label>

          <input
            id="expectedSalary"
            name="expectedSalary"
            type="number"
            min="0"
            step="0.01"
            value={form.expectedSalary ?? ""}
            onChange={handleChange}
          />
        </div>

        <div className={`${styles.formGroup} ${styles.fullWidth}`}>
          <label htmlFor="notes">Notes</label>

          <textarea
            id="notes"
            name="notes"
            rows={4}
            maxLength={2000}
            value={form.notes ?? ""}
            onChange={handleChange}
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
            {saving ? "Submitting..." : "Submit Application"}
          </button>
        </div>
      </form>
    </div>
  );
}