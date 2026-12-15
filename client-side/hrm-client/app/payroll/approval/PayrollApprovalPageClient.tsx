"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";

import { approvePayroll } from "@/api-gateway/payroll.api";

import styles from "@/app/payroll/Payroll.module.css";

export default function PayrollApprovalPage() {
  const [payrollPeriodId, setPayrollPeriodId] = useState("");

  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    const confirmed = window.confirm(
      "Are you sure you want to approve this payroll period?"
    );

    if (!confirmed) return;

    setLoading(true);
    setMessage("");
    setError("");

    try {
      await approvePayroll(payrollPeriodId);

      setMessage(
        "Payroll approval request completed successfully."
      );

      setPayrollPeriodId("");
    } catch (error) {
      console.error("Payroll approval failed:", error);
      setError(
        "Payroll approval failed. Check the period status and your permissions."
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <h1>Payroll Approval</h1>

      <div className={styles.card}>
        <h2>Approve Payroll Period</h2>

        <p>
          Before approving, ensure that payroll calculations have
          completed and all payroll records have been reviewed.
        </p>

        <form onSubmit={handleSubmit} className={styles.form}>
          <div>
            <label>Payroll Period UUID</label>

            <input
              type="text"
              value={payrollPeriodId}
              onChange={(event) =>
                setPayrollPeriodId(event.target.value)
              }
              placeholder="Enter payroll period UUID"
              required
            />
          </div>

          {error && <p className={styles.error}>{error}</p>}

          {message && <p className={styles.success}>{message}</p>}

          <button
            type="submit"
            disabled={loading}
            className={styles.button}
          >
            {loading ? "Approving..." : "Approve Payroll"}
          </button>
        </form>
      </div>

      <div className={styles.actions}>
        <Link href="/payroll/periods" className={styles.backLink}>
          Payroll Periods
        </Link>

        <Link href="/payroll/records" className={styles.backLink}>
          Review Payroll Records
        </Link>
      </div>
    </div>
  );
}