"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getPayrollRecords } from "@/api-gateway/payroll.api";

import type {
  PayrollRecordResponse,
  PayrollStatus,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

interface PayrollPage {
  content: PayrollRecordResponse[];
  totalPages: number;
  totalElements: number;
  number: number;
  first: boolean;
  last: boolean;
}

interface PayrollFilters {
  employeeId: string;
  payrollPeriodId: string;
  status: PayrollStatus | "";
  currency: string;
}

export default function PayrollRecordsPage() {
  const [records, setRecords] = useState<PayrollRecordResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [filters, setFilters] = useState<PayrollFilters>({
    employeeId: "",
    payrollPeriodId: "",
    status: "",
    currency: "",
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadRecords(pageNumber = 0) {
    setLoading(true);
    setError("");

    try {
      const data: PayrollPage = await getPayrollRecords(
        pageNumber,
        20,
        {
          employeeId: filters.employeeId || undefined,
          payrollPeriodId: filters.payrollPeriodId || undefined,
          status: filters.status || undefined,
          currency: filters.currency || undefined,
        }
      );

      setRecords(data.content);
      setPage(data.number);
      setTotalPages(data.totalPages);
    } catch {
      setError("Failed to load payroll records.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;

    getPayrollRecords(0, 20)
      .then((data) => {
        if (!active) return;

        setRecords(data.content);
        setPage(data.number);
        setTotalPages(data.totalPages);
      })
      .catch((error) => {
        if (!active) return;

        console.error("Failed to load payroll records:", error);
        setError("Failed to load payroll records.");
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) {
    const { name, value } = event.target;

    setFilters((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function handleSearch(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    loadRecords(0);
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Payroll Records</h1>

        <Link href="/payroll/periods" className={styles.button}>
          Payroll Periods
        </Link>
      </div>

      <form
        onSubmit={handleSearch}
        className={`${styles.form} ${styles.filters}`}
      >
        <div>
          <label>Employee UUID</label>
          <input
            name="employeeId"
            value={filters.employeeId}
            onChange={handleChange}
            placeholder="Employee UUID"
          />
        </div>

        <div>
          <label>Payroll Period UUID</label>
          <input
            name="payrollPeriodId"
            value={filters.payrollPeriodId}
            onChange={handleChange}
            placeholder="Payroll period UUID"
          />
        </div>

        <div>
          <label>Status</label>
          <select
            name="status"
            value={filters.status}
            onChange={handleChange}
          >
            <option value="">All statuses</option>
            <option value="DRAFT">Draft</option>
            <option value="PROCESSED">Processed</option>
            <option value="SUBMITTED">Submitted</option>
            <option value="APPROVED">Approved</option>
            <option value="CANCELED">Canceled</option>
            <option value="REJECTED">Rejected</option>
          </select>
        </div>

        <div>
          <label>Currency</label>
          <input
            name="currency"
            value={filters.currency}
            onChange={handleChange}
            placeholder="e.g. ETB"
          />
        </div>

        <button
          type="submit"
          disabled={loading}
          className={styles.button}
        >
          Search
        </button>
      </form>

      {loading && <p>Loading payroll records...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && records.length === 0 && (
        <p>No payroll records found.</p>
      )}

      {!loading && records.length > 0 && (
        <>
          <div className={styles.tableContainer}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Employee</th>
                  <th>Payroll Period</th>
                  <th>Basic Salary</th>
                  <th>Total Earnings</th>
                  <th>Total Deductions</th>
                  <th>Net Salary</th>
                  <th>Currency</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {records.map((record) => (
                  <tr key={record.id}>
                    <td>
                      <Link href={`/payroll/records/${record.id}`}>
                        {record.employeeName}
                      </Link>
                      <br />
                      {record.employeeCode}
                    </td>

                    <td>{record.periodName}</td>
                    <td>{record.basicSalary}</td>
                    <td>{record.totalEarnings}</td>
                    <td>{record.totalDeductions}</td>
                    <td>{record.netSalary}</td>
                    <td>{record.currency}</td>
                    <td>{record.status}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className={styles.pagination}>
            <button
              type="button"
              disabled={page === 0 || loading}
              onClick={() => loadRecords(page - 1)}
              className={styles.button}
            >
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              type="button"
              disabled={page + 1 >= totalPages || loading}
              onClick={() => loadRecords(page + 1)}
              className={styles.button}
            >
              Next
            </button>
          </div>
        </>
      )}

      <Link href="/payroll" className={styles.backLink}>
        Back to Payroll
      </Link>
    </div>
  );
}