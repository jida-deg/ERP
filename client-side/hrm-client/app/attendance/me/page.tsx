"use client";

import { useCallback, useEffect, useState } from "react";
import apiClient from "@/api-gateway/axios";
import type { AttendancePage } from "@/api-gateway/attendance.types";
import styles from "./MyAttendance.module.css";

export default function MyAttendancePage() {
  const [records, setRecords] = useState<AttendancePage["content"]>([]);
  const [remarks, setRemarks] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const loadAttendance = useCallback(async () => {
    try {
      setError("");
      const { data } = await apiClient.get<AttendancePage>("/attendance/me", {
        params: { page: 0, size: 30 },
      });
      setRecords(data.content);
    } catch (loadError: unknown) {
      console.error("Failed to load personal attendance:", loadError);
      setError("Unable to load your attendance records.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void Promise.resolve().then(loadAttendance);
  }, [loadAttendance]);

  async function submitAttendance(action: "check-in" | "check-out") {
    try {
      setSaving(true);
      setError("");
      await apiClient.post(`/attendance/me/${action}`, { remarks });
      setRemarks("");
      await loadAttendance();
    } catch (saveError: unknown) {
      console.error(`Failed to ${action}:`, saveError);
      setError(`Unable to ${action}. Please try again.`);
    } finally {
      setSaving(false);
    }
  }

  return (
    <main className={styles.page}>
      <header className={styles.pageHeader}>
        <p className={styles.eyebrow}>Self service</p>
        <h1>My Attendance</h1>
        <p>Record today&apos;s check-in or check-out and review your history.</p>
      </header>

      <section className={styles.actionCard} aria-label="Record attendance">
        <label className={styles.noteField}>
          Note
          <input
            value={remarks}
            maxLength={500}
            onChange={(event) => setRemarks(event.target.value)}
            placeholder="Add an optional note"
          />
        </label>
        <div className={styles.actions}>
          <button
            className={styles.primaryButton}
            disabled={saving}
            onClick={() => void submitAttendance("check-in")}
          >
            Check in
          </button>
          <button
            className={styles.secondaryButton}
            disabled={saving}
            onClick={() => void submitAttendance("check-out")}
          >
            Check out
          </button>
        </div>
      </section>

      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}

      <section className={styles.historySection}>
        <div className={styles.sectionHeader}>
          <div>
            <h2>Attendance history</h2>
            <p>Your latest attendance records</p>
          </div>
          {!loading && (
            <span className={styles.recordCount}>{records.length} records</span>
          )}
        </div>
        {loading ? (
          <div className={styles.emptyState} role="status">
            Loading attendance...
          </div>
        ) : (
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr><th>Date</th><th>Check in</th><th>Check out</th><th>Status</th></tr>
              </thead>
              <tbody>
                {records.map((record) => (
                  <tr key={record.id}>
                    <td>{record.attendanceDate}</td>
                    <td>{record.checkIn ?? "-"}</td>
                    <td>{record.checkOut ?? "-"}</td>
                    <td>
                      <span className={styles.status}>{record.status}</span>
                    </td>
                  </tr>
                ))}
                {records.length === 0 && (
                  <tr>
                    <td className={styles.emptyCell} colSpan={4}>
                      No attendance records yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </main>
  );
}
