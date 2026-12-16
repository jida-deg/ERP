"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { getEmployees } from "@/api-gateway/employee.api";
import { checkOut } from "@/api-gateway/attendance.api";

import type { AttendanceStatus } from "@/api-gateway/attendance.types";

import styles from "./CheckOut.module.css";

function getCurrentLocalDateTime() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;

  return new Date(now.getTime() - offset)
    .toISOString()
    .slice(0, 16);
}

export default function CheckOutPageClient() {
  const router = useRouter();

  const [employees, setEmployees] = useState<
    Awaited<ReturnType<typeof getEmployees>>
  >([]);

  const [employeeId, setEmployeeId] = useState("");
  const [checkOutTime, setCheckOutTime] = useState(getCurrentLocalDateTime());
  const [remarks, setRemarks] = useState("");
  const [status, setStatus] = useState<AttendanceStatus>("PRESENT");

  const [loading, setLoading] = useState(false);
  const [loadingEmployees, setLoadingEmployees] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadEmployees() {
      try {
        const response = await getEmployees();
        setEmployees(response);
      } catch (err) {
        console.error("Failed to load employees:", err);
        setError("Unable to load employees.");
      } finally {
        setLoadingEmployees(false);
      }
    }

    loadEmployees();
  }, []);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setLoading(true);
      setError("");

      await checkOut({
        employeeId,
        checkOutTime,
        remarks: remarks || undefined,
        status,
      });

      router.push("/attendance");
      router.refresh();
    } catch (err) {
      console.error("Check-out failed:", err);
      setError("Unable to record check-out. Please check the information.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Employee Check-out</h1>
        <Link href="/attendance">Back to Attendance</Link>
      </div>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="employeeId">Employee</label>

          <select
            id="employeeId"
            value={employeeId}
            onChange={(event) => setEmployeeId(event.target.value)}
            required
            disabled={loadingEmployees}
          >
            <option value="">
              {loadingEmployees ? "Loading employees..." : "Select Employee"}
            </option>

            {employees.map((employee) => (
              <option key={employee.id} value={employee.id}>
                {employee.employeeCode} - {employee.firstName}{" "}
                {employee.lastName}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="checkOutTime">Check-out Time</label>

          <input
            id="checkOutTime"
            type="datetime-local"
            value={checkOutTime}
            onChange={(event) => setCheckOutTime(event.target.value)}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="status">Attendance Status</label>

          <select
            id="status"
            value={status}
            onChange={(event) =>
              setStatus(event.target.value as AttendanceStatus)
            }
            required
          >
            <option value="PRESENT">Present</option>
            <option value="LATE">Late</option>
            <option value="HALF_DAY">Half Day</option>
            <option value="ABSENT">Absent</option>
            <option value="ON_LEAVE">On Leave</option>
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="remarks">Remarks</label>

          <textarea
            id="remarks"
            value={remarks}
            onChange={(event) => setRemarks(event.target.value)}
            maxLength={500}
            rows={4}
          />
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button
          type="submit"
          disabled={loading || loadingEmployees || employees.length === 0}
        >
          {loading ? "Recording..." : "Record Check-out"}
        </button>
      </form>
    </div>
  );
}