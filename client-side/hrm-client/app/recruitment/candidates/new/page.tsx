"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { registerCandidate } from "@/api-gateway/recruitment.api";
import type { CandidateRequest } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function NewCandidatePage() {
  const router = useRouter();

  const [form, setForm] = useState<CandidateRequest>({
    firstName: "",
    lastName: "",
    email: "",
    phoneNumber: "",
    address: "",
    resumeUrl: "",
    coverLetter: "",
  });

  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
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

      await registerCandidate(form);

      router.push("/recruitment/candidates");
      router.refresh();
    } catch {
      setError("Failed to register candidate. Check the entered information.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Register Candidate</h1>
          <p>Enter the candidate's personal information.</p>
        </div>

        <Link
          href="/recruitment/candidates"
          className={styles.actionLink}
        >
          Back to Candidates
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <label>
          First Name
          <input
            name="firstName"
            value={form.firstName}
            onChange={handleChange}
            maxLength={100}
            required
          />
        </label>

        <label>
          Last Name
          <input
            name="lastName"
            value={form.lastName}
            onChange={handleChange}
            maxLength={100}
            required
          />
        </label>

        <label>
          Email
          <input
            type="email"
            name="email"
            value={form.email}
            onChange={handleChange}
            maxLength={150}
            required
          />
        </label>

        <label>
          Phone Number
          <input
            name="phoneNumber"
            value={form.phoneNumber ?? ""}
            onChange={handleChange}
            maxLength={20}
          />
        </label>

        <label>
          Address
          <input
            name="address"
            value={form.address ?? ""}
            onChange={handleChange}
            maxLength={255}
          />
        </label>

        <label>
          Resume URL
          <input
            type="url"
            name="resumeUrl"
            value={form.resumeUrl ?? ""}
            onChange={handleChange}
            placeholder="https://example.com/resume.pdf"
          />
        </label>

        <label className={styles.fullWidth}>
          Cover Letter
          <textarea
            name="coverLetter"
            value={form.coverLetter ?? ""}
            onChange={handleChange}
            rows={6}
          />
        </label>

        <div className={styles.formActions}>
          <button type="submit" disabled={saving}>
            {saving ? "Registering..." : "Register Candidate"}
          </button>

          <Link href="/recruitment/candidates">
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}