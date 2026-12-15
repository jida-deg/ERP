"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getEmployeeEmploymentHistory,
} from "@/api-gateway/employment.api";

import type {
  EmploymentHistoryResponse,
} from "@/api-gateway/employment.types";

import styles from "./EmployeeHistory.module.css";

export default function EmployeeHistoryPage() {
  const params = useParams();
  const employeeId = params.employeeId as string;

  const [history, setHistory] = useState<EmploymentHistoryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadHistory() {
      try {
        setLoading(true);

        const data = await getEmployeeEmploymentHistory(employeeId);

        setHistory(data);
      } catch (error) {
        console.error("Failed to load employee history:", error);
        setError("Failed to load employee employment history.");
      } finally {
        setLoading(false);
      }
    }

    if (employeeId) {
      loadHistory();
    }
  }, [employeeId]);

  const employee = history[0];

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employee Employment History</h1>

          {employee && (
            <p>
              {employee.employeeName} ({employee.employeeCode})
            </p>
          )}
        </div>

        <Link
          href={`/employment/employee/${employeeId}`}
          className={styles.backButton}
        >
          Back to Employee Contracts
        </Link>
      </div>

      {loading && (
        <p className={styles.message}>Loading employment history...</p>
      )}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && history.length === 0 && (
        <div className={styles.empty}>
          No employment history found for this employee.
        </div>
      )}

      {!loading && !error && history.length > 0 && (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Change Type</th>
                <th>Contract ID</th>
                <th>Previous Value</th>
                <th>New Value</th>
                <th>Effective Date</th>
                <th>Reason</th>
                <th>Changed By</th>
                <th>Created At</th>
              </tr>
            </thead>

            <tbody>
              {history.map((record) => (
                <tr key={record.id}>
                  <td>{record.changeType}</td>

                  <td>
                    {record.contractId ? (
                      <Link href={`/employment/${record.contractId}`}>
                        View Contract
                      </Link>
                    ) : (
                      "—"
                    )}
                  </td>

                  <td>{record.previousValue ?? "—"}</td>
                  <td>{record.newValue ?? "—"}</td>
                  <td>{record.effectiveDate}</td>
                  <td>{record.reason ?? "—"}</td>
                  <td>{record.changedBy}</td>

                  <td>
                    {new Date(record.createdAt).toLocaleString()}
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