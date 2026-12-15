"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getSalaryStructures } from "@/api-gateway/payroll.api";
import type { SalaryStructureResponse } from "@/api-gateway/payroll.types";

import styles from "../Payroll.module.css";

export default function SalaryStructuresPage() {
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
      } catch {
        setError("Unable to load salary structures.");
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
          <h1>Salary Structures</h1>
          <p>Manage salary structures used for employee compensation.</p>
        </div>

        <Link
          href="/payroll/structures/new"
          className={styles.primaryButton}
        >
          Create Structure
        </Link>
      </div>

      {loading && <p>Loading salary structures...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && structures.length === 0 && (
        <p>No salary structures available.</p>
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
                <th>Actions</th>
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
                    {" | "}
                    <Link
                      href={`/payroll/structures/${structure.id}/edit`}
                    >
                      Edit
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}