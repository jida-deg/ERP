"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import { getPayrollPeriodById } from "@/api-gateway/payroll.api";
import type { PayrollPeriodResponse } from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function PayrollPeriodDetailsPage() {
  const params = useParams();
  const id = params.id as string;

  const [period, setPeriod] = useState<PayrollPeriodResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadPeriod() {
      try {
        const data = await getPayrollPeriodById(id);
        setPeriod(data);
      } catch {
        setError("Failed to load payroll period.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadPeriod();
    }
  }, [id]);

  if (loading) {
    return <p>Loading payroll period...</p>;
  }

  if (error) {
    return <p className={styles.error}>{error}</p>;
  }

  if (!period) {
    return <p>Payroll period not found.</p>;
  }

  return (
    <div className={styles.container}>
      <h1>{period.periodName}</h1>

      <div className={styles.card}>
        <h2>Period Information</h2>

        <p>
          <strong>Period Name:</strong> {period.periodName}
        </p>

        <p>
          <strong>Start Date:</strong> {period.startDate}
        </p>

        <p>
          <strong>End Date:</strong> {period.endDate}
        </p>

        <p>
          <strong>Status:</strong> {period.status}
        </p>

        <p>
          <strong>Processed At:</strong>{" "}
          {period.processedAt ?? "Not processed"}
        </p>

        <p>
          <strong>Approved At:</strong>{" "}
          {period.approvedAt ?? "Not approved"}
        </p>

        <p>
          <strong>Approved By:</strong>{" "}
          {period.approvedBy ?? "Not approved"}
        </p>

        <p>
          <strong>Created At:</strong> {period.createdAt}
        </p>

        <p>
          <strong>Updated At:</strong> {period.updatedAt}
        </p>
      </div>

      <div className={styles.actions}>
        <Link
          href={`/payroll/records?payrollPeriodId=${period.id}`}
          className={styles.button}
        >
          View Payroll Records
        </Link>

        <Link
          href="/payroll/periods"
          className={styles.backLink}
        >
          Back to Payroll Periods
        </Link>
      </div>
    </div>
  );
}