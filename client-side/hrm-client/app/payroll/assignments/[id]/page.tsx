"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import {
  getSalaryAssignmentById,
  deactivateSalaryAssignment,
} from "@/api-gateway/payroll.api";

import type {
  SalaryAssignmentResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function SalaryAssignmentDetailsPage() {
  const params = useParams();
  const router = useRouter();

  const id = params.id as string;

  const [assignment, setAssignment] =
    useState<SalaryAssignmentResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadAssignment() {
      try {
        const data = await getSalaryAssignmentById(id);
        setAssignment(data);
      } catch {
        setError("Failed to load salary assignment.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadAssignment();
    }
  }, [id]);

  async function handleDeactivate() {
    if (!assignment) return;

    const confirmed = window.confirm(
      "Are you sure you want to deactivate this salary assignment?"
    );

    if (!confirmed) return;

    setSubmitting(true);
    setError("");

    try {
      const updated = await deactivateSalaryAssignment(id);
      setAssignment(updated);
      router.refresh();
    } catch {
      setError("Failed to deactivate salary assignment.");
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Loading salary assignment...</p>;
  }

  if (error && !assignment) {
    return <p className={styles.error}>{error}</p>;
  }

  if (!assignment) {
    return <p>Salary assignment not found.</p>;
  }

  return (
    <div className={styles.container}>
      <h1>Salary Assignment Details</h1>

      <div className={styles.card}>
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

        <p>
          <strong>Created At:</strong> {assignment.createdAt}
        </p>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      {assignment.status !== "INACTIVE" && (
        <button
          type="button"
          onClick={handleDeactivate}
          disabled={submitting}
          className={styles.dangerButton}
        >
          {submitting ? "Deactivating..." : "Deactivate Assignment"}
        </button>
      )}

      <Link href="/payroll/assignments" className={styles.backLink}>
        Back to Salary Assignments
      </Link>
    </div>
  );
}