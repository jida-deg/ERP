"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import { getSalaryStructureById } from "@/api-gateway/payroll.api";
import type { SalaryStructureResponse } from "@/api-gateway/payroll.types";

import styles from "../../Payroll.module.css";

export default function SalaryStructureDetailsPage() {
  const params = useParams<{ id: string }>();
  const id = params.id;

  const [structure, setStructure] =
    useState<SalaryStructureResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadStructure() {
      try {
        const data = await getSalaryStructureById(id);
        setStructure(data);
      } catch {
        setError("Unable to load salary structure.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadStructure();
    }
  }, [id]);

  if (loading) {
    return <p>Loading salary structure...</p>;
  }

  if (error || !structure) {
    return <p className={styles.error}>{error || "Structure not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>{structure.name}</h1>
          <p>Salary structure details</p>
        </div>

        <div>
          <Link
            href={`/payroll/structures/${structure.id}/edit`}
            className={styles.primaryButton}
          >
            Edit Structure
          </Link>
          {" "}
          <Link
            href="/payroll/structures"
            className={styles.navigationButton}
          >
            Back
          </Link>
        </div>
      </div>

      <section className={styles.form}>
        <h2>Structure Information</h2>

        <p><strong>Name:</strong> {structure.name}</p>

        <p>
          <strong>Description:</strong>{" "}
          {structure.description || "-"}
        </p>

        <p><strong>Currency:</strong> {structure.currency}</p>

        <p>
          <strong>Status:</strong>{" "}
          {structure.active ? "Active" : "Inactive"}
        </p>

        <p>
          <strong>Created:</strong>{" "}
          {new Date(structure.createdAt).toLocaleString()}
        </p>

        <p>
          <strong>Last Updated:</strong>{" "}
          {new Date(structure.updatedAt).toLocaleString()}
        </p>
      </section>

      <div style={{ marginTop: "20px" }}>
        <Link
          href={`/payroll/structures/${structure.id}/components`}
          className={styles.primaryButton}
        >
          View Salary Components
        </Link>
      </div>
    </div>
  );
}