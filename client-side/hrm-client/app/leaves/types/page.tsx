"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getLeaveTypes } from "@/api-gateway/leave.api";
import type { LeaveTypeResponse } from "@/api-gateway/leave.types";

import styles from "./LeaveTypes.module.css";

export default function LeaveTypesPage() {
  const [leaveTypes, setLeaveTypes] = useState<LeaveTypeResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadLeaveTypes() {
      try {
        const data = await getLeaveTypes();
        setLeaveTypes(data);
      } catch (error) {
        console.error("Failed to load leave types:", error);
        setError("Unable to load leave types.");
      } finally {
        setLoading(false);
      }
    }

    loadLeaveTypes();
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Leave Types</h1>
          <p>Manage available employee leave categories.</p>
        </div>

        <Link href="/leaves/types/new" className={styles.addButton}>
          + Create Leave Type
        </Link>
      </div>

      {loading ? (
        <p>Loading leave types...</p>
      ) : error ? (
        <p className={styles.error}>{error}</p>
      ) : leaveTypes.length === 0 ? (
        <p>No leave types found.</p>
      ) : (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Default Days</th>
                <th>Paid</th>
                <th>Active</th>
              </tr>
            </thead>

            <tbody>
              {leaveTypes.map((type) => (
                <tr key={type.id}>
                  <td>{type.code}</td>
                  <td>{type.name}</td>
                  <td>{type.defaultDays}</td>
                  <td>{type.paid ? "Yes" : "No"}</td>
                  <td>
                    <span
                      className={
                        type.active ? styles.active : styles.inactive
                      }
                    >
                      {type.active ? "Active" : "Inactive"}
                    </span>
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