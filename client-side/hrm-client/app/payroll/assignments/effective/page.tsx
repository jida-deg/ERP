"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";

import { getEffectiveSalaryAssignment } from "@/api-gateway/payroll.api";

import type {
  SalaryAssignmentResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function EffectiveSalaryAssignmentPage() {
  const [employeeId, setEmployeeId] = useState("");
  const [date, setDate] = useState("");

  const [assignment, setAssignment] =
    useState<SalaryAssignmentResponse | null>(null);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setLoading(true);
    setError("");
    setAssignment(null);

    try {
      const data = await getEffectiveSalaryAssignment(
        employeeId,
        date
      );

      setAssignment(data);
    } catch {
      setError(
        "No effective salary assignment was found, or the request failed."
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <h1>Effective Salary Assignment</h1>

      <p>
        Find the salary assignment applicable to an employee on a
        specific date.
      </p>

      <form onSubmit={handleSearch} className={styles.form}>
        <div>
          <label>Employee UUID</label>

          <input
            type="text"
            value={employeeId}
            onChange={(event) => setEmployeeId(event.target.value)}
            required
            placeholder="Enter employee UUID"
          />
        </div>

        <div>
          <label>Effective Date</label>

          <input
            type="date"
            value={date}
            onChange={(event) => setDate(event.target.value)}
            required
          />
        </div>

        <button
          type="submit"
          disabled={loading}
          className={styles.button}
        >
          {loading ? "Searching..." : "Find Assignment"}
        </button>
      </form>

      {error && <p className={styles.error}>{error}</p>}

      {assignment && (
        <div className={styles.card}>
          <h2>Assignment Details</h2>

          <p>
            <strong>Employee:</strong> {assignment.employeeName}
          </p>

          <p>
            <strong>Employee Code:</strong> {assignment.employeeCode}
          </p>

          <p>
            <strong>Salary Structure:</strong>{" "}
            {assignment.salaryStructureName}
          </p>

          <p>
            <strong>Currency:</strong> {assignment.currency}
          </p>

          <p>
            <strong>Effective From:</strong> {assignment.effectiveFrom}
          </p>

          <p>
            <strong>Effective To:</strong>{" "}
            {assignment.effectiveTo ?? "No end date"}
          </p>

          <p>
            <strong>Status:</strong> {assignment.status}
          </p>
        </div>
      )}

      <Link href="/payroll/assignments" className={styles.backLink}>
        Back to Salary Assignments
      </Link>
    </div>
  );
}