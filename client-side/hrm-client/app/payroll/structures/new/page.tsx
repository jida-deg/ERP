"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { createSalaryStructure } from "@/api-gateway/payroll.api";
import type { SalaryStructureRequest } from "@/api-gateway/payroll.types";

import styles from "../../Payroll.module.css";

export default function NewSalaryStructurePage() {
  const router = useRouter();

  const [formData, setFormData] = useState<SalaryStructureRequest>({
    name: "",
    description: "",
    currency: "",
    active: true,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) {
    const { name, value } = e.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();

    setLoading(true);
    setError("");

    try {
      await createSalaryStructure(formData);
      router.push("/payroll/structures");
      router.refresh();
    } catch {
      setError("Failed to create salary structure.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Create Salary Structure</h1>
          <p>Define a salary structure for employee compensation.</p>
        </div>

        <Link
          href="/payroll/structures"
          className={styles.navigationButton}
        >
          Back
        </Link>
      </div>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="name">Structure Name</label>
          <input
            id="name"
            name="name"
            value={formData.name}
            onChange={handleChange}
            required
            maxLength={100}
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
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="currency">Currency</label>
          <input
            id="currency"
            name="currency"
            value={formData.currency}
            onChange={handleChange}
            required
            minLength={3}
            maxLength={3}
            placeholder="ETB"
          />
        </div>

        <div className={styles.checkboxGroup}>
          <input
            id="active"
            type="checkbox"
            checked={formData.active}
            onChange={(e) =>
              setFormData((previous) => ({
                ...previous,
                active: e.target.checked,
              }))
            }
          />
          <label htmlFor="active">Active</label>
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button
          type="submit"
          className={styles.primaryButton}
          disabled={loading}
        >
          {loading ? "Creating..." : "Create Structure"}
        </button>
      </form>
    </div>
  );
}