"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";

import {
  calculatePayroll,
  calculateEmployeePayroll,
  recalculatePayroll,
} from "@/api-gateway/payroll.api";

import styles from "@/app/payroll/Payroll.module.css";

export default function PayrollCalculationsPage() {
  const [payrollPeriodId, setPayrollPeriodId] = useState("");
  const [employeeId, setEmployeeId] = useState("");
  const [payrollRecordId, setPayrollRecordId] = useState("");

  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function handleCalculateAll(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setLoading(true);
    setMessage("");
    setError("");

    try {
      await calculatePayroll(payrollPeriodId);

      setMessage("Payroll calculation started successfully.");
    } catch {
      setError("Failed to calculate payroll for the period.");
    } finally {
      setLoading(false);
    }
  }

  async function handleCalculateEmployee(
    event: FormEvent<HTMLFormElement>
  ) {
    event.preventDefault();

    setLoading(true);
    setMessage("");
    setError("");

    try {
      await calculateEmployeePayroll(
        payrollPeriodId,
        employeeId
      );

      setMessage("Employee payroll calculated successfully.");
    } catch {
      setError("Failed to calculate employee payroll.");
    } finally {
      setLoading(false);
    }
  }

  async function handleRecalculate(
    event: FormEvent<HTMLFormElement>
  ) {
    event.preventDefault();

    setLoading(true);
    setMessage("");
    setError("");

    try {
      await recalculatePayroll(payrollRecordId);

      setMessage("Payroll record recalculated successfully.");
    } catch {
      setError("Failed to recalculate payroll record.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <h1>Payroll Calculations</h1>

      <p>
        Calculate payroll for an entire period, an individual employee,
        or recalculate an existing record.
      </p>

      {message && <p className={styles.success}>{message}</p>}
      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.card}>
        <h2>1. Calculate Entire Payroll Period</h2>

        <form onSubmit={handleCalculateAll} className={styles.form}>
          <label>Payroll Period UUID</label>

          <input
            value={payrollPeriodId}
            onChange={(event) =>
              setPayrollPeriodId(event.target.value)
            }
            required
            placeholder="Enter payroll period UUID"
          />

          <button
            type="submit"
            disabled={loading}
            className={styles.button}
          >
            {loading ? "Processing..." : "Calculate Payroll"}
          </button>
        </form>
      </div>

      <div className={styles.card}>
        <h2>2. Calculate Individual Employee</h2>

        <form
          onSubmit={handleCalculateEmployee}
          className={styles.form}
        >
          <label>Payroll Period UUID</label>

          <input
            value={payrollPeriodId}
            onChange={(event) =>
              setPayrollPeriodId(event.target.value)
            }
            required
            placeholder="Enter payroll period UUID"
          />

          <label>Employee UUID</label>

          <input
            value={employeeId}
            onChange={(event) =>
              setEmployeeId(event.target.value)
            }
            required
            placeholder="Enter employee UUID"
          />

          <button
            type="submit"
            disabled={loading}
            className={styles.button}
          >
            {loading ? "Processing..." : "Calculate Employee Payroll"}
          </button>
        </form>
      </div>

      <div className={styles.card}>
        <h2>3. Recalculate Existing Payroll Record</h2>

        <form onSubmit={handleRecalculate} className={styles.form}>
          <label>Payroll Record UUID</label>

          <input
            value={payrollRecordId}
            onChange={(event) =>
              setPayrollRecordId(event.target.value)
            }
            required
            placeholder="Enter payroll record UUID"
          />

          <button
            type="submit"
            disabled={loading}
            className={styles.button}
          >
            {loading ? "Processing..." : "Recalculate"}
          </button>
        </form>
      </div>

      <div className={styles.actions}>
        <Link href="/payroll/periods" className={styles.backLink}>
          Payroll Periods
        </Link>

        <Link href="/payroll/records" className={styles.backLink}>
          Payroll Records
        </Link>
      </div>
    </div>
  );
}