"use client";

import axios from "axios";
import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getEmploymentContractById,
} from "@/api-gateway/employment.api";

import type {
  EmploymentContractResponse,
} from "@/api-gateway/employment.types";

import styles from "./EmploymentDetails.module.css";

const uuidPattern =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export default function EmploymentDetailsPage() {
  const params = useParams();
  const id = params.id as string;

  const [contract, setContract] =
    useState<EmploymentContractResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadContract() {
      try {
        setLoading(true);
        setError("");

        // if (!uuidPattern.test(id)) {
        //   setError("The contract ID in this URL is not a valid UUID.");
        //   return;
        // }

        const data = await getEmploymentContractById(id);

        setContract(data);
      } catch (error) {
        console.error("Failed to load employment contract:", error);
        setError(getRequestErrorMessage(error));
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadContract();
    }
  }, [id]);

  if (loading) {
    return <p className={styles.message}>Loading contract...</p>;
  }

  if (error || !contract) {
    return (
      <div className={styles.container}>
        <p className={styles.error}>
          {error || "Employment contract not found."}
        </p>

        <Link href="/employment" className={styles.backButton}>
          Back to Employment
        </Link>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employment Contract Details</h1>
          <p>{contract.contractNumber}</p>
        </div>

        <div className={styles.actions}>
          <Link
            href={`/employment/${contract.id}/history`}
            className={styles.historyButton}
          >
            View History
          </Link>

          {contract.status === "DRAFT" && (
            <Link
              href={`/employment/${contract.id}/edit`}
              className={styles.editButton}
            >
              Edit Contract
            </Link>
          )}

          <Link href="/employment" className={styles.backButton}>
            Back
          </Link>
        </div>
      </div>

      <section className={styles.card}>
        <h2>Employee Information</h2>

        <div className={styles.grid}>
          <Detail label="Employee Name" value={contract.employeeName} />
          <Detail label="Employee Code" value={contract.employeeCode} />
          <Detail label="Employee ID" value={contract.employeeId} />
        </div>
      </section>

      <section className={styles.card}>
        <h2>Contract Information</h2>

        <div className={styles.grid}>
          <Detail label="Contract Number" value={contract.contractNumber} />
          <Detail label="Contract Type" value={contract.contractType} />
          <Detail label="Employment Type" value={contract.employmentType} />
          <Detail label="Status" value={contract.status} />
          <Detail label="Start Date" value={contract.startDate} />
          <Detail label="End Date" value={contract.endDate} />
          <Detail
            label="Probation Start"
            value={contract.probationStartDate}
          />
          <Detail
            label="Probation End"
            value={contract.probationEndDate}
          />
        </div>
      </section>

      <section className={styles.card}>
        <h2>Salary Information</h2>

        <div className={styles.grid}>
          <Detail
            label="Basic Salary"
            value={
              contract.basicSalary !== null
                ? `${contract.basicSalary.toLocaleString()} ${contract.currency}`
                : "Not specified"
            }
          />

          <Detail label="Currency" value={contract.currency} />
        </div>
      </section>

      <section className={styles.card}>
        <h2>Job Description</h2>
        <p className={styles.longText}>
          {contract.jobDescription || "No job description provided."}
        </p>
      </section>

      <section className={styles.card}>
        <h2>Terms and Conditions</h2>
        <p className={styles.longText}>
          {contract.termsAndConditions || "No terms and conditions provided."}
        </p>
      </section>

      <section className={styles.card}>
        <h2>Record Information</h2>

        <div className={styles.grid}>
          <Detail label="Created At" value={contract.createdAt} />
          <Detail label="Last Updated" value={contract.updatedAt} />
        </div>
      </section>
    </div>
  );
}

function getRequestErrorMessage(error: unknown): string {
  if (axios.isAxiosError<{ message?: unknown }>(error)) {
    const message = error.response?.data?.message;

    if (typeof message === "string" && message.trim()) {
      return message;
    }
  }

  return "Failed to load employment contract.";
}

function Detail({
  label,
  value,
}: {
  label: string;
  value: string | number | null;
}) {
  return (
    <div className={styles.detail}>
      <span>{label}</span>
      <strong>{value ?? "Not specified"}</strong>
    </div>
  );
}