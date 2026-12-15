"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { createPayrollPeriod } from "@/api-gateway/payroll.api";
import type { PayrollPeriodRequest } from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function NewPayrollPeriodPage() {
  const router = useRouter();

  const [formData, setFormData] = useState<PayrollPeriodRequest>({
    periodName: "",
    startDate: "",
    endDate: "",
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement>
  ) {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setLoading(true);
    setError("");

    if (formData.endDate < formData.startDate) {
      setError("End date cannot be before start date.");
      setLoading(false);
      return;
    }

    try {
      await createPayrollPeriod(formData);

      router.push("/payroll/periods");
      router.refresh();
    } catch {
      setError("Failed to create payroll period.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <h1>Create Payroll Period</h1>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div>
          <label>Period Name</label>

          <input
            type="text"
            name="periodName"
            value={formData.periodName}
            onChange={handleChange}
            maxLength={100}
            placeholder="December 2026"
            required
          />
        </div>

        <div>
          <label>Start Date</label>

          <input
            type="date"
            name="startDate"
            value={formData.startDate}
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <label>End Date</label>

          <input
            type="date"
            name="endDate"
            value={formData.endDate}
            onChange={handleChange}
            min={formData.startDate || undefined}
            required
          />
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button
          type="submit"
          disabled={loading}
          className={styles.button}
        >
          {loading ? "Creating..." : "Create Payroll Period"}
        </button>

        <Link
          href="/payroll/periods"
          className={styles.backLink}
        >
          Cancel
        </Link>
      </form>
    </div>
  );
}