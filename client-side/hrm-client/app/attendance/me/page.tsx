"use client";

import { useCallback, useEffect, useState } from "react";
import apiClient from "@/api-gateway/axios";
import type { AttendancePage } from "@/api-gateway/attendance.types";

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
    <main style={{ padding: 32 }}>
      <h1>My Attendance</h1>
      <p>Record today&apos;s check-in or check-out and review your history.</p>
      <label>
        Note
        <input
          value={remarks}
          maxLength={500}
          onChange={(event) => setRemarks(event.target.value)}
          style={{ display: "block", margin: "8px 0 16px", padding: 8, width: 320 }}
        />
      </label>
      <div style={{ display: "flex", gap: 12 }}>
        <button disabled={saving} onClick={() => void submitAttendance("check-in")}>
          Check in
        </button>
        <button disabled={saving} onClick={() => void submitAttendance("check-out")}>
          Check out
        </button>
      </div>
      {error && <p role="alert">{error}</p>}
      {loading ? <p>Loading attendance...</p> : (
        <table style={{ marginTop: 24, borderCollapse: "collapse" }}>
          <thead>
            <tr><th>Date</th><th>Check in</th><th>Check out</th><th>Status</th></tr>
          </thead>
          <tbody>
            {records.map((record) => (
              <tr key={record.id}>
                <td>{record.attendanceDate}</td>
                <td>{record.checkIn ?? "-"}</td>
                <td>{record.checkOut ?? "-"}</td>
                <td>{record.status}</td>
              </tr>
            ))}
            {records.length === 0 && <tr><td colSpan={4}>No attendance records yet.</td></tr>}
          </tbody>
        </table>
      )}
    </main>
  );
}
