"use client";
import { useEffect, useState } from "react";
import Link from "next/link";

import {
  getDepartments,
} from "@/api-gateway/department.api";

import type {
  DepartmentResponse,
  DepartmentPage,
} from "@/api-gateway/department.types";

import styles from "./Departments.module.css";

export default function DepartmentsPage() {
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    async function loadDepartments() {
      try {
        setLoading(true);
        setError("");

        const result: DepartmentPage = await getDepartments(page, 10);

        setDepartments(result.content);
        setTotalPages(result.totalPages);
      } catch (err) {
        console.error("Failed to load departments:", err);
        setError("Unable to load departments.");
      } finally {
        setLoading(false);
      }
    }

    loadDepartments();
  }, [page]);

  return (
    <section className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Departments</h1>
          <p>Manage your organization&apos;s departments.</p>
        </div>

        <Link href="/departments/new" className={styles.addButton}>
          + Add Department
        </Link>
      </div>

      {loading && <p>Loading departments...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && (
        <>
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Department Code</th>
                  <th>Department Name</th>
                  <th>Parent Department</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {departments.length === 0 ? (
                  <tr>
                    <td colSpan={5} className={styles.empty}>
                      No departments found.
                    </td>
                  </tr>
                ) : (
                  departments.map((department) => (
                    <tr key={department.id}>
                      <td>{department.departmentCode}</td>
                      <td>{department.name}</td>
                      <td>
                        {department.parentDepartmentName || "None"}
                      </td>
                      <td>{department.status}</td>
                      <td>
                        <Link href={`/departments/${department.id}`}>
                          View
                        </Link>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          <div className={styles.pagination}>
            <button
              onClick={() => setPage((current) => current - 1)}
              disabled={page === 0}
            >
              Previous
            </button>

            <span>
              Page {page + 1} of {Math.max(totalPages, 1)}
            </span>

            <button
              onClick={() => setPage((current) => current + 1)}
              disabled={page + 1 >= totalPages}
            >
              Next
            </button>
          </div>
        </>
      )}
    </section>
  );
}