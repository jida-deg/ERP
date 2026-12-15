"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import { getApplicationsByVacancy } from "@/api-gateway/recruitment.api";
import type { JobApplicationResponse } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function VacancyApplicationsPage() {
  const params = useParams();
  const router = useRouter();

  const vacancyId = params.id as string;

  const [applications, setApplications] = useState<
    JobApplicationResponse[]
  >([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadApplications() {
      try {
        const data = await getApplicationsByVacancy(vacancyId);
        setApplications(data);
      } catch {
        setError("Failed to load applications.");
      } finally {
        setLoading(false);
      }
    }

    if (vacancyId) {
      loadApplications();
    }
  }, [vacancyId]);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Vacancy Applications</h1>
          <p>Review candidates who applied for this vacancy.</p>
        </div>

        <button
          type="button"
          onClick={() => router.back()}
        >
          Back
        </button>
      </div>

      {loading && <p>Loading applications...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && applications.length === 0 && (
        <p>No applications found for this vacancy.</p>
      )}

      {!loading && !error && applications.length > 0 && (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Candidate</th>
                <th>Email</th>
                <th>Application Date</th>
                <th>Expected Salary</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {applications.map((application) => (
                <tr key={application.id}>
                  <td>{application.candidateName}</td>
                  <td>{application.candidateEmail}</td>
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