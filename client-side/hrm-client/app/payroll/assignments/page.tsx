"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import {
  getEmployeeSalaryAssignments,
} from "@/api-gateway/payroll.api";

import type {
  SalaryAssignmentResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function SalaryAssignmentsPage() {
  const [employeeId, setEmployeeId] = useState("");
  const [assignments, setAssignments] = useState<
    SalaryAssignmentResponse[]
  >([]);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function searchAssignments() {
    if (!employeeId.trim()) {
      setError("Enter an employee UUID.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      const data = await getEmployeeSalaryAssignments(employeeId);
      setAssignments(data);
    } catch {
      setError("Failed to load salary assignments.");
      setAssignments([]);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    setAssignments([]);
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Salary Assignments</h1>

        <Link
          href="/payroll/assignments/new"
          className={styles.button}
        >
          Create Assignment
        </Link>
      </div>

      <div className={styles.form}>
        <label>Employee UUID</label>

        <input
          type="text"
          value={employeeId}
          onChange={(event) => setEmployeeId(event.target.value)}
          placeholder="Enter employee UUID"
        />

        <button
          type="button"
          onClick={searchAssignments}
          disabled={loading}
          className={styles.button}
        >
          {loading ? "Searching..." : "Search"}
        </button>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      {assignments.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Employee</th>
                <th>Salary Structure</th>
                <th>Currency</th>
                <th>Effective From</th>
                <th>Effective To</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {assignments.map((assignment) => (
                <tr key={assignment.id}>
                  <td>
                    {assignment.employeeName}
                    <br />
                    {assignment.employeeCode}
                  </td>

                  <td>{assignment.salaryStructureName}</td>
                  <td>{assignment.currency}</td>
                  <td>{assignment.effectiveFrom}</td>
                  <td>{assignment.effectiveTo ?? "No end date"}</td>
                  <td>{assignment.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {!loading && assignments.length === 0 && !error && (
        <p>Search using an employee UUID to view assignments.</p>
      )}

      <Link href="/payroll" className={styles.backLink}>
        Back to Payroll
      </Link>
    </div>
  );
}