"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { getCandidates } from "@/api-gateway/recruitment.api";
import type { CandidateResponse } from "@/api-gateway/recruitment.types";

import styles from "../RecruitmentList.module.css";

export default function CandidatesPage() {
  const [candidates, setCandidates] = useState<CandidateResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadCandidates() {
      try {
        const data = await getCandidates();
        setCandidates(data);
      } catch {
        setError("Failed to load candidates.");
      } finally {
        setLoading(false);
      }
    }

    loadCandidates();
  }, []);

  if (loading) {
    return (
      <p className={styles.message} role="status">
        Loading candidates...
      </p>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Candidates</h1>
          <p>Manage registered job candidates.</p>
        </div>

        <Link
          href="/recruitment/candidates/new"
          className={styles.primaryButton}
        >
          Register Candidate
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      {candidates.length === 0 ? (
        <p className={styles.message}>No candidates found.</p>
      ) : (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Full Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Registered At</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>
              {candidates.map((candidate) => (
                <tr key={candidate.id}>
                  <td>
                    {candidate.firstName} {candidate.lastName}
                  </td>

                  <td>{candidate.email}</td>

                  <td>{candidate.phoneNumber || "Not provided"}</td>

                  <td>
                    {new Date(candidate.createdAt).toLocaleDateString()}
                  </td>

                  <td>
                    <Link
                      href={`/recruitment/candidates/${candidate.id}`}
                      className={styles.actionLink}
                    >
                      View Profile
                    </Link>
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