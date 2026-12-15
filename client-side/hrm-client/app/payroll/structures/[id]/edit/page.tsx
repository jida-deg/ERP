"use client";

import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import {
  getSalaryStructureById,
  updateSalaryStructure,
} from "@/api-gateway/payroll.api";

import type {
  SalaryStructureRequest,
} from "@/api-gateway/payroll.types";

import styles from "../../../Payroll.module.css";

export default function EditSalaryStructurePage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();

  const [formData, setFormData] = useState<SalaryStructureRequest>({
    name: "",
    description: "",
    currency: "",
    active: true,
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadStructure() {
      try {
        const structure = await getSalaryStructureById(id);

        setFormData({
          name: structure.name,
          description: structure.description ?? "",
          currency: structure.currency,
          active: structure.active,
        });
      } catch {
        setError("Unable to load salary structure.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadStructure();
    }
  }, [id]);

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

    setSaving(true);
    setError("");

    try {
      await updateSalaryStructure(id, formData);

      router.push(`/payroll/structures/${id}`);
      router.refresh();
    } catch {
      setError("Failed to update salary structure.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading salary structure...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Edit Salary Structure</h1>
          <p>Update salary structure information.</p>
        </div>

        <Link
          href={`/payroll/structures/${id}`}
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
          disabled={saving}
        >
          {saving ? "Saving..." : "Update Structure"}
        </button>
      </form>
    </div>
  );
}