"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import {
  getSalaryStructures,
} from "@/api-gateway/payroll.api";

import type {
  SalaryStructureResponse,
} from "@/api-gateway/payroll.types";

import styles from "./Payroll.module.css";

export default function PayrollPage() {
  const [structures, setStructures] = useState<
    SalaryStructureResponse[]
  >([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadStructures() {
      try {
        const data = await getSalaryStructures();
        setStructures(data);
      } catch (error) {
        console.error("Failed to load salary structures:", error);
        setError("Failed to load salary structures.");
      } finally {
        setLoading(false);
      }
    }

    loadStructures();
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Payroll Management</h1>
          <p>Manage employee salaries and payroll processing.</p>
        </div>

        <Link
          href="/payroll/structures/new"
          className={styles.primaryButton}
        >
          Create Salary Structure
        </Link>
      </div>

      <div className={styles.navigation}>
        <Link href="/payroll/structures">Salary Structures</Link>
        <Link href="/payroll/components">Salary Components</Link>
        <Link href="/payroll/assignments">Salary Assignments</Link>
        <Link href="/payroll/periods">Payroll Periods</Link>
        <Link href="/payroll/records">Payroll Records</Link>
      </div>

      <section className={styles.section}>
        <h2>Salary Structures</h2>

        {loading && <p>Loading salary structures...</p>}

        {error && <p className={styles.error}>{error}</p>}

        {!loading && !error && structures.length === 0 && (
          <p>No salary structures found.</p>
        )}

        {!loading && structures.length > 0 && (
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Description</th>
                  <th>Currency</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {structures.map((structure) => (
                  <tr key={structure.id}>
                    <td>{structure.name}</td>
                    <td>{structure.description || "-"}</td>
                    <td>{structure.currency}</td>
                    <td>
                      {structure.active ? "Active" : "Inactive"}
                    </td>
                    <td>
                      <Link
                        href={`/payroll/structures/${structure.id}`}
                      >
                        View
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}