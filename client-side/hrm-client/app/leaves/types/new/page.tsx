"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { createLeaveType } from "@/api-gateway/leave.api";

import styles from "./LeaveTypeForm.module.css";

export default function NewLeaveTypePage() {
  const router = useRouter();

  const [formData, setFormData] = useState({
    code: "",
    name: "",
    description: "",
    defaultDays: 0,
    paid: true,
    active: true,
  });

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLTextAreaElement
    >
  ) {
    const { name, value, type } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]:
        type === "checkbox"
          ? (event.target as HTMLInputElement).checked
          : name === "defaultDays"
            ? Number(value)
            : value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSubmitting(true);
      setError("");

      await createLeaveType(formData);

      router.push("/leaves/types");
    } catch (error) {
      console.error("Failed to create leave type:", error);
      setError("Unable to create leave type.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Create Leave Type</h1>
        <Link href="/leaves/types">Back to Leave Types</Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="code">Leave Code</label>
          <input
            id="code"
            name="code"
            value={formData.code}
            onChange={handleChange}
            maxLength={30}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="name">Leave Name</label>
          <input
            id="name"
            name="name"
            value={formData.name}
            onChange={handleChange}
            maxLength={100}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            name="description"
            value={formData.description}
            onChange={handleChange}
            maxLength={500}
            rows={4}
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="defaultDays">Default Days</label>
          <input
            id="defaultDays"
            name="defaultDays"
            type="number"
            min="0"
            value={formData.defaultDays}
            onChange={handleChange}
            required
          />
        </div>

        <label className={styles.checkbox}>
          <input
            type="checkbox"
            name="paid"
            checked={formData.paid}
            onChange={handleChange}
          />
          Paid Leave
        </label>

        <label className={styles.checkbox}>
          <input
            type="checkbox"
            name="active"
            checked={formData.active}
            onChange={handleChange}
          />
          Active
        </label>

        <button type="submit" disabled={submitting}>
          {submitting ? "Creating..." : "Create Leave Type"}
        </button>
      </form>
    </div>
  );
}