"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getEmployeeContracts,
} from "@/api-gateway/employment.api";

import type {
  EmploymentContractResponse,
} from "@/api-gateway/employment.types";

import styles from "./EmployeeContracts.module.css";

export default function EmployeeContractsPage() {
  const params = useParams();
  const employeeId = params.employeeId as string;

  const [contracts, setContracts] = useState<EmploymentContractResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadContracts() {
      try {
        setLoading(true);

        const data = await getEmployeeContracts(employeeId);

        setContracts(data);
      } catch (error) {
        console.error("Failed to load employee contracts:", error);
        setError("Failed to load employee contracts.");
      } finally {
        setLoading(false);
      }
    }

    if (employeeId) {
      loadContracts();
    }
  }, [employeeId]);

  const employee = contracts[0];

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employee Employment Contracts</h1>

          {employee && (
            <p>
              {employee.employeeName} ({employee.employeeCode})
            </p>
          )}
        </div>

        <Link href="/employment" className={styles.backButton}>
          Back to Employment
        </Link>
      </div>

      {loading && (
        <p className={styles.message}>Loading employee contracts...</p>
      )}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && contracts.length === 0 && (
        <div className={styles.empty}>
          No employment contracts found for this employee.
        </div>
      )}

      {!loading && !error && contracts.length > 0 && (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Contract Number</th>
                <th>Contract Type</th>
                <th>Employment Type</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {contracts.map((contract) => (
                <tr key={contract.id}>
                  <td>{contract.contractNumber}</td>
                  <td>{contract.contractType}</td>
                  <td>{contract.employmentType}</td>
                  <td>{contract.startDate}</td>
                  <td>{contract.endDate ?? "—"}</td>

                  <td>
                    <span
                      className={`${styles.status} ${
                        styles[contract.status.toLowerCase()]
                      }`}
                    >
                      {contract.status}
                    </span>
                  </td>

                  <td>
                    <Link href={`/employment/${contract.id}`}>
                      View Contract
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