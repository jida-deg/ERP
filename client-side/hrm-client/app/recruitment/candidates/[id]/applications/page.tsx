"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import { getApplicationsByCandidate } from "@/api-gateway/recruitment.api";
import type { JobApplicationResponse } from "@/api-gateway/recruitment.types";

import styles from "../../../Recruitment.module.css";

export default function CandidateApplicationsPage() {
  const params = useParams();
  const router = useRouter();

  const candidateId = params.id as string;

  const [applications, setApplications] = useState<
    JobApplicationResponse[]
  >([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadApplications() {
      try {
        const data = await getApplicationsByCandidate(candidateId);
        setApplications(data);
      } catch {
        setError("Failed to load candidate applications.");
      } finally {
        setLoading(false);
      }
    }

    if (candidateId) {
      loadApplications();
    }
  }, [candidateId]);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Candidate Applications</h1>
          <p>View all applications submitted by this candidate.</p>
        </div>

        <button type="button" onClick={() => router.back()}>
          Back
        </button>
      </div>

      {loading && <p>Loading applications...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && applications.length === 0 && (
        <p>This candidate has not submitted any applications.</p>
      )}

      {!loading && !error && applications.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Vacancy Code</th>
                <th>Vacancy Title</th>
                <th>Application Date</th>
                <th>Expected Salary</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {applications.map((application) => (
                <tr key={application.id}>
                  <td>{application.vacancyCode}</td>
                  <td>{application.vacancyTitle}</td>
                  <td>
                    {new Date(
                      application.applicationDate
                    ).toLocaleDateString()}
                  </td>
                  <td>
                    {application.expectedSalary ?? "Not specified"}
                  </td>
                  <td>{application.status}</td>
                  <td>
                    <Link
                      href={`/recruitment/applications/${application.id}`}
                    >
                      View Details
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