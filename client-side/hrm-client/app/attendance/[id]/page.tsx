"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import { getAttendanceById } from "@/api-gateway/attendance.api";
import type { AttendanceResponse } from "@/api-gateway/attendance.types";

import styles from "./AttendanceDetails.module.css";

export default function AttendanceDetailsPage() {
  const params = useParams<{ id: string }>();

  const [attendance, setAttendance] =
    useState<AttendanceResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadAttendance() {
      try {
        const response = await getAttendanceById(params.id);
        setAttendance(response);
      } catch (err) {
        console.error("Failed to load attendance:", err);
        setError("Unable to load attendance details.");
      } finally {
        setLoading(false);
      }
    }

    loadAttendance();
  }, [params.id]);

  if (loading) {
    return <p>Loading attendance...</p>;
  }

  if (error || !attendance) {
    return <p className={styles.error}>{error || "Record not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Attendance Details</h1>

        <Link href="/attendance">Back to Attendance</Link>
      </div>

      <div className={styles.card}>
        <div>
          <span>Employee Code</span>
          <strong>{attendance.employeeCode}</strong>
        </div>

        <div>
          <span>Attendance Date</span>
          <strong>{attendance.attendanceDate}</strong>
        </div>

        <div>
          <span>Check-in</span>
          <strong>
            {attendance.checkIn
              ? new Date(attendance.checkIn).toLocaleString()
              : "-"}
          </strong>
        </div>

        <div>
          <span>Check-out</span>
          <strong>
            {attendance.checkOut
              ? new Date(attendance.checkOut).toLocaleString()
              : "-"}
          </strong>
        </div>

        <div>
          <span>Working Hours</span>
          <strong>{attendance.workingHours ?? "-"}</strong>
        </div>

        <div>
          <span>Overtime Hours</span>
          <strong>{attendance.overtimeHours ?? "-"}</strong>
        </div>

        <div>
          <span>Status</span>
          <strong>{attendance.status}</strong>
        </div>

        <div>
          <span>Check-in Remarks</span>
          <strong>{attendance.checkInRemarks || "-"}</strong>
        </div>

        <div>
          <span>Check-out Remarks</span>
          <strong>{attendance.checkOutRemarks || "-"}</strong>
        </div>
      </div>
    </div>
  );
}