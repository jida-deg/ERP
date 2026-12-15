"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getPayrollPeriods } from "@/api-gateway/payroll.api";

import type {
  PayrollPeriodResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function PayrollPeriodsPage() {
  const [periods, setPeriods] = useState<PayrollPeriodResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadPeriods() {
      try {
        const data = await getPayrollPeriods();
        setPeriods(data);
      } catch {
        setError("Failed to load payroll periods.");
      } finally {
        setLoading(false);
      }
    }

    loadPeriods();
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Payroll Periods</h1>

        <Link
          href="/payroll/periods/new"
          className={styles.button}
        >
          Create Payroll Period
        </Link>
      </div>

      {loading && <p>Loading payroll periods...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && periods.length === 0 && (
        <p>No payroll periods have been created.</p>
      )}

      {!loading && periods.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Period Name</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Status</th>
                <th>Processed At</th>
                <th>Approved At</th>
              </tr>
            </thead>

            <tbody>
              {periods.map((period) => (
                <tr key={period.id}>
                  <td>
                    <Link href={`/payroll/periods/${period.id}`}>
                      {period.periodName}
                    </Link>
                  </td>

                  <td>{period.startDate}</td>
                  <td>{period.endDate}</td>
                  <td>{period.status}</td>
                  <td>{period.processedAt ?? "-"}</td>
                  <td>{period.approvedAt ?? "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Link href="/payroll" className={styles.backLink}>
        Back to Payroll
      </Link>
    </div>
  );
}