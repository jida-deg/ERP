"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getLeaveRequests } from "@/api-gateway/leave.api";

import type {
  LeaveRequestResponse,
  LeaveSearchCriteria,
} from "@/api-gateway/leave.types";

import styles from "./Leaves.module.css";

interface LeavePage {
  content: LeaveRequestResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export default function LeavesPage() {
  const [leaves, setLeaves] = useState<LeaveRequestResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [filters, setFilters] = useState<LeaveSearchCriteria>({
    status: undefined,
    startDate: "",
    endDate: "",
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadLeaves() {
    try {
      setLoading(true);
      setError("");

      const data: LeavePage = await getLeaveRequests(
        page,
        10,
        filters
      );

      setLeaves(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      console.error("Failed to load leave requests:", error);
      setError("Unable to load leave requests.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadLeaves();
  }, [page]);

  function handleFilterChange(
    field: keyof LeaveSearchCriteria,
    value: string
  ) {
    setFilters((previous) => ({
      ...previous,
      [field]: value,
    }));
  }

  function applyFilters() {
    setPage(0);
    loadLeavesWithFilters();
  }

  async function loadLeavesWithFilters() {
    try {
      setLoading(true);
      setError("");

      const data: LeavePage = await getLeaveRequests(
        0,
        10,
        filters
      );

      setLeaves(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      console.error("Failed to filter leave requests:", error);
      setError("Unable to filter leave requests.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Leave Management</h1>
          <p>Manage employee leave requests.</p>
        </div>

        <Link href="/leaves/new" className={styles.addButton}>
          + New Leave Request
        </Link>
      </div>

      <div className={styles.filters}>
        <select
          value={filters.status ?? ""}
          onChange={(event) =>
            handleFilterChange("status", event.target.value)
          }
        >
          <option value="">All Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
          <option value="CANCELLED">Cancelled</option>
        </select>

        <input
          type="date"
          value={filters.startDate ?? ""}
          onChange={(event) =>
            handleFilterChange("startDate", event.target.value)
          }
        />

        <input
          type="date"
          value={filters.endDate ?? ""}
          onChange={(event) =>
            handleFilterChange("endDate", event.target.value)
          }
        />

        <button onClick={applyFilters}>
          Apply Filters
        </button>
      </div>

      {loading ? (
        <p>Loading leave requests...</p>
      ) : error ? (
        <p className={styles.error}>{error}</p>
      ) : leaves.length === 0 ? (
        <p>No leave requests found.</p>
      ) : (
        <>
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Employee</th>
                  <th>Leave Type</th>
                  <th>Start Date</th>
                  <th>End Date</th>
                  <th>Total Days</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {leaves.map((leave) => (
                  <tr key={leave.id}>
                    <td>
                      <strong>{leave.employeeName}</strong>
                      <small>{leave.employeeCode}</small>
                    </td>

                    <td>{leave.leaveTypeName}</td>
                    <td>{leave.startDate}</td>
                    <td>{leave.endDate}</td>
                    <td>{leave.totalDays}</td>

                    <td>
                      <span
                        className={`${styles.status} ${
                          styles[leave.status.toLowerCase()]
                        }`}
                      >
                        {leave.status}
                      </span>
                    </td>

                    <td>
                      <Link href={`/leaves/${leave.id}`}>
                        View
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className={styles.pagination}>
            <button
              disabled={page === 0}
              onClick={() => setPage((previous) => previous - 1)}
            >
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((previous) => previous + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
}