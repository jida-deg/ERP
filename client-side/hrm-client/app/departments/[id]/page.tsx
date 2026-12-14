"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import {
  deleteDepartment,
  getDepartmentById,
} from "@/api-gateway/department.api";
import type { DepartmentResponse } from "@/api-gateway/department.types";

import styles from "./DepartmentDetails.module.css";

export default function DepartmentDetailsPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const id = params.id;

  const [department, setDepartment] =
    useState<DepartmentResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState("");

  async function handleDelete() {
    if (!department) return;

    const confirmed = window.confirm(
      `Delete department "${department.name}"? This action cannot be undone.`
    );
    if (!confirmed) return;

    try {
      setDeleting(true);
      setError("");
      await deleteDepartment(department.id);
      router.push("/departments");
      router.refresh();
    } catch (err) {
      console.error("Failed to delete department:", err);
      setError("Unable to delete department.");
    } finally {
      setDeleting(false);
    }
  }

  useEffect(() => {
    async function loadDepartment() {
      try {
        setLoading(true);

        const result = await getDepartmentById(id);
        setDepartment(result);
      } catch (err) {
        console.error("Failed to load department:", err);
        setError("Unable to load department details.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadDepartment();
    }
  }, [id]);

  if (loading) {
    return <p>Loading department details...</p>;
  }

  if (error || !department) {
    return <p className={styles.error}>{error || "Department not found."}</p>;
  }

  return (
    <section className={styles.container}>
      <div className={styles.header}>
        <h1>Department Details</h1>

        <div>
          <Link href={`/departments/${department.id}/edit`}>
            Edit Department
          </Link>

          <button
            type="button"
            onClick={handleDelete}
            className={styles.deleteButton}
            disabled={deleting}
          >
            {deleting ? "Deleting..." : "Delete Department"}
          </button>

          <Link href="/departments">
            Back to Departments
          </Link>
        </div>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.card}>
        <div className={styles.detail}>
          <span>Department Code</span>
          <strong>{department.departmentCode}</strong>
        </div>

        <div className={styles.detail}>
          <span>Department Name</span>
          <strong>{department.name}</strong>
        </div>

        <div className={styles.detail}>
          <span>Description</span>
          <strong>{department.description || "No description"}</strong>
        </div>

        <div className={styles.detail}>
          <span>Parent Department</span>
          <strong>{department.parentDepartmentName || "None"}</strong>
        </div>

        <div className={styles.detail}>
          <span>Status</span>
          <strong>{department.status}</strong>
        </div>

        <div className={styles.detail}>
          <span>Created At</span>
          <strong>
            {new Date(department.createdAt).toLocaleString()}
          </strong>
        </div>

        <div className={styles.detail}>
          <span>Updated At</span>
          <strong>
            {new Date(department.updatedAt).toLocaleString()}
          </strong>
        </div>
      </div>
    </section>
  );
}