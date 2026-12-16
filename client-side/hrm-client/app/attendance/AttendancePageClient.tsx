"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getAttendance } from "@/api-gateway/attendance.api";

import type {
  AttendanceResponse,
  AttendanceStatus,
} from "@/api-gateway/attendance.types";

import styles from "./Attendance.module.css";

export default function AttendancePageClient() {
  const [records, setRecords] = useState<AttendanceResponse[]>([]);

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [status, setStatus] = useState<AttendanceStatus | "">("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadAttendance() {
      try {
        setLoading(true);
        setError("");

        const response = await getAttendance(page, 10, {
          status: status || undefined,
          startDate: startDate || undefined,
          endDate: endDate || undefined,
        });

        setRecords(response.content);
        setTotalPages(response.totalPages);
      } catch (err) {
        console.error("Failed to load attendance:", err);
        setError("Unable to load attendance records.");
      } finally {
        setLoading(false);
      }
    }

    loadAttendance();
  }, [page, status, startDate, endDate]);

  function handleFilterChange(
    event: React.ChangeEvent<HTMLSelectElement>
  ) {
    setStatus(event.target.value as AttendanceStatus | "");
    setPage(0);
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Attendance</h1>
          <p>Manage employee attendance records.</p>
        </div>

        <div className={styles.actions}>
          <Link href="/attendance/check-in" className={styles.checkInButton}>
            Check In
          </Link>

          <Link href="/attendance/check-out" className={styles.checkOutButton}>
            Check Out
          </Link>
        </div>
      </div>

      <div className={styles.filters}>
        <div>
          <label htmlFor="status">Status</label>

          <select
            id="status"
            value={status}
            onChange={handleFilterChange}
          >
            <option value="">All Statuses</option>
            <option value="PRESENT">Present</option>
            <option value="LATE">Late</option>
            <option value="ABSENT">Absent</option>
            <option value="HALF_DAY">Half Day</option>
            <option value="ON_LEAVE">On Leave</option>
          </select>
        </div>

        <div>
          <label htmlFor="startDate">Start Date</label>

          <input
            id="startDate"
            type="date"
            value={startDate}
            onChange={(event) => {
              setStartDate(event.target.value);
              setPage(0);
            }}
          />
        </div>

        <div>
          <label htmlFor="endDate">End Date</label>

          <input
            id="endDate"
            type="date"
            value={endDate}
            onChange={(event) => {
              setEndDate(event.target.value);
              setPage(0);
            }}
          />
        </div>
      </div>

      {loading && <p>Loading attendance records...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && (
        <>
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Employee Code</th>
                  <th>Date</th>
                  <th>Check In</th>
                  <th>Check Out</th>
                  <th>Working Hours</th>
                  <th>Overtime</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {records.length === 0 ? (
                  <tr>
                    <td colSpan={8} className={styles.empty}>
                      No attendance records found.
                    </td>
                  </tr>
                ) : (
                  records.map((record) => (
                    <tr key={record.id}>
                      <td>{record.employeeCode}</td>

                      <td>{record.attendanceDate}</td>

                      <td>
                        {record.checkIn
                          ? new Date(record.checkIn).toLocaleTimeString()
                          : "-"}
                      </td>

                      <td>
                        {record.checkOut
                          ? new Date(record.checkOut).toLocaleTimeString()
                          : "-"}
                      </td>

                      <td>{record.workingHours ?? "-"}</td>

                      <td>{record.overtimeHours ?? "-"}</td>

                      <td>{record.status}</td>

                      <td>
                        <Link
                          href={`/attendance/${record.id}`}
                          className={styles.viewButton}
                        >
                          View
                        </Link>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          <div className={styles.pagination}>
            <button
              disabled={page === 0}
              onClick={() => setPage((current) => current - 1)}
            >
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((current) => current + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
}