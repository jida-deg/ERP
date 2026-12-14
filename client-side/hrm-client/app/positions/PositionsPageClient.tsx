"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getPositions } from "@/api-gateway/position.api";
import type { PositionResponse } from "@/api-gateway/position.types";

import styles from "./Positions.module.css";

export default function PositionsPage() {
  const [positions, setPositions] = useState<PositionResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadPositions() {
      try {
        setLoading(true);
        setError("");

        const response = await getPositions(page, 10);

        setPositions(response.content);
        setTotalPages(response.totalPages);
      } catch (err) {
        console.error("Failed to load positions:", err);
        setError("Unable to load positions.");
      } finally {
        setLoading(false);
      }
    }

    loadPositions();
  }, [page]);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Positions</h1>
          <p>Manage organizational job positions.</p>
        </div>

        <Link href="/positions/new" className={styles.addButton}>
          + Add Position
        </Link>
      </div>

      {loading && <p>Loading positions...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && (
        <>
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Position Code</th>
                  <th>Position Title</th>
                  <th>Department</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {positions.length === 0 ? (
                  <tr>
                    <td colSpan={5} className={styles.empty}>
                      No positions found.
                    </td>
                  </tr>
                ) : (
                  positions.map((position) => (
                    <tr key={position.id}>
                      <td>{position.positionCode}</td>
                      <td>{position.title}</td>
                      <td>{position.departmentName}</td>
                      <td>{position.status}</td>
                      <td>
                        <Link
                          href={`/positions/${position.id}`}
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
              onClick={() => setPage((current) => current - 1)}
              disabled={page === 0}
            >
              Previous
            </button>

            <span>
              Page {page + 1} of {totalPages}
            </span>

            <button
              onClick={() => setPage((current) => current + 1)}
              disabled={page + 1 >= totalPages}
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
}