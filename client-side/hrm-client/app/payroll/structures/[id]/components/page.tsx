"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getSalaryStructureById,
  getSalaryComponents,
} from "@/api-gateway/payroll.api";

import type {
  SalaryStructureResponse,
  SalaryComponentResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function SalaryComponentsPage() {
  const params = useParams();
  const id = params.id as string;

  const [structure, setStructure] =
    useState<SalaryStructureResponse | null>(null);

  const [components, setComponents] =
    useState<SalaryComponentResponse[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        const [structureData, componentData] = await Promise.all([
          getSalaryStructureById(id),
          getSalaryComponents(id),
        ]);

        setStructure(structureData);
        setComponents(componentData);
      } catch {
        setError("Failed to load salary components.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadData();
    }
  }, [id]);

  if (loading) {
    return <p>Loading salary components...</p>;
  }

  if (error) {
    return <p className={styles.error}>{error}</p>;
  }

  if (!structure) {
    return <p>Salary structure not found.</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>{structure.name} - Components</h1>
          <p>
            Currency: {structure.currency}
          </p>
        </div>

        <Link
          href={`/payroll/structures/${id}/components/new`}
          className={styles.button}
        >
          Add Component
        </Link>
      </div>

      {components.length === 0 ? (
        <p>No salary components have been added yet.</p>
      ) : (
        <div className={styles.tableContainer}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Component Name</th>
                <th>Component Type</th>
                <th>Calculation Type</th>
                <th>Amount</th>
                <th>Percentage</th>
                <th>Taxable</th>
                <th>Active</th>
              </tr>
            </thead>

            <tbody>
              {components.map((component) => (
                <tr key={component.id}>
                  <td>{component.componentName}</td>
                  <td>{component.componentType}</td>
                  <td>{component.calculationType}</td>
                  <td>{component.amount ?? "-"}</td>
                  <td>{component.percentage ?? "-"}</td>
                  <td>{component.taxable ? "Yes" : "No"}</td>
                  <td>{component.active ? "Active" : "Inactive"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Link href="/payroll/structures" className={styles.backLink}>
        Back to Salary Structures
      </Link>
    </div>
  );
}