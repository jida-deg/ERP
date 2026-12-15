
"use client";

import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";

import { getCandidateById } from "@/api-gateway/recruitment.api";
import type { CandidateResponse } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function CandidateDetailsPage() {
  const params = useParams();
  const router = useRouter();

  const id = params.id as string;

  const [candidate, setCandidate] = useState<CandidateResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadCandidate() {
      try {
        const data = await getCandidateById(id);
        setCandidate(data);
      } catch {
        setError("Failed to load candidate details.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadCandidate();
    }
  }, [id]);

  if (loading) {
    return <p>Loading candidate...</p>;
  }

  if (error || !candidate) {
    return <p>{error || "Candidate not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Candidate Profile</h1>
          <p>View candidate information and application details.</p>
        </div>

        <button
          type="button"
          onClick={() => router.push("/recruitment/candidates")}
        >
          Back to Candidates
        </button>
      </div>

      <div className={styles.details}>
        <h2>
          {candidate.firstName} {candidate.lastName}
        </h2>

        <div className={styles.detailGrid}>
          <div>
            <strong>Email</strong>
            <p>{candidate.email}</p>
          </div>

          <div>
            <strong>Phone</strong>
            <p>{candidate.phoneNumber || "Not provided"}</p>
          </div>

          <div>
            <strong>Address</strong>
            <p>{candidate.address || "Not provided"}</p>
          </div>

          <div>
            <strong>Registered</strong>
            <p>{new Date(candidate.createdAt).toLocaleString()}</p>
          </div>

          <div>
            <strong>Last Updated</strong>
            <p>{new Date(candidate.updatedAt).toLocaleString()}</p>
          </div>

          <div className={styles.fullWidth}>
            <strong>Resume</strong>
            {candidate.resumeUrl ? (
              <p>
                <a
                  href={candidate.resumeUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  View Resume
                </a>
              </p>
            ) : (
              <p>Not provided</p>
            )}
          </div>

          <div className={styles.fullWidth}>
            <strong>Cover Letter</strong>
            <p>{candidate.coverLetter || "Not provided"}</p>
          </div>
        </div>
      </div>
    </div>
  );
}