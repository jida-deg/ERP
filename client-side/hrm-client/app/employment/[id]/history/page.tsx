"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getContractEmploymentHistory,
} from "@/api-gateway/employment.api";

import type {
  EmploymentHistoryResponse,
} from "@/api-gateway/employment.types";

import styles from "./EmploymentHistory.module.css";

export default function EmploymentHistoryPage() {
  const params = useParams();
  const id = params.id as string;

  const [history, setHistory] = useState<EmploymentHistoryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadHistory() {
      try {
        setLoading(true);

        const data = await getContractEmploymentHistory(id);

        setHistory(data);
      } catch (error) {
        console.error("Failed to load employment history:", error);
        setError("Failed to load employment history.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadHistory();
    }
  }, [id]);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Contract History</h1>
          <p>Review changes made to this employment contract.</p>
        </div>

        <Link
          href={`/employment/${id}`}
          className={styles.backButton}
        >
          Back to Contract
        </Link>
      </div>

      {loading && <p className={styles.message}>Loading history...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && history.length === 0 && (
        <div className={styles.empty}>
          No history records found for this contract.
        </div>
      )}

      {!loading && !error && history.length > 0 && (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Change Type</th>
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