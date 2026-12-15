"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import {
  createSalaryAssignment,
  getSalaryStructures,
} from "@/api-gateway/payroll.api";

import type {
  SalaryAssignmentRequest,
  SalaryStructureResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function NewSalaryAssignmentPage() {
  const router = useRouter();

  const [structures, setStructures] = useState<
    SalaryStructureResponse[]
  >([]);

  const [formData, setFormData] = useState({
    employeeId: "",
    salaryStructureId: "",
    effectiveFrom: "",
    effectiveTo: "",
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadStructures() {
      try {
        const data = await getSalaryStructures();
        setStructures(data);
      } catch {
        setError("Failed to load salary structures.");
      }
    }

    loadStructures();
  }, []);

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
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

    const data: SalaryAssignmentRequest = {
      employeeId: formData.employeeId,
      salaryStructureId: formData.salaryStructureId,
      effectiveFrom: formData.effectiveFrom,
      effectiveTo: formData.effectiveTo || null,
    };

    try {
      await createSalaryAssignment(data);
      router.push("/payroll/assignments");
      router.refresh();
    } catch {
      setError("Failed to create salary assignment.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <h1>Create Salary Assignment</h1>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div>
          <label>Employee ID</label>
          <input
            type="text"
            name="employeeId"
            value={formData.employeeId}
            onChange={handleChange}
            placeholder="Enter employee UUID"
            required
          />
        </div>

        <div>
          <label>Salary Structure</label>
          <select
            name="salaryStructureId"
            value={formData.salaryStructureId}
            onChange={handleChange}
            required
          >
            <option value="">Select salary structure</option>

            {structures
              .filter((structure) => structure.active)
              .map((structure) => (
                <option key={structure.id} value={structure.id}>
                  {structure.name} ({structure.currency})
                </option>
              ))}
          </select>
        </div>

        <div>
          <label>Effective From</label>
          <input
            type="date"
            name="effectiveFrom"
            value={formData.effectiveFrom}
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <label>Effective To (Optional)</label>
          <input
            type="date"
            name="effectiveTo"
            value={formData.effectiveTo}
            onChange={handleChange}
            min={formData.effectiveFrom || undefined}
          />
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button
          type="submit"
          disabled={loading || structures.length === 0}
          className={styles.button}
        >
          {loading ? "Saving..." : "Create Assignment"}
        </button>

        <Link
          href="/payroll"
          className={styles.backLink}
        >
          Cancel
        </Link>
      </form>
    </div>
  );
}