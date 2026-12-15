"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import {
  getEmploymentContracts,
} from "@/api-gateway/employment.api";

import type {
  EmploymentContractResponse,
  EmploymentSearchCriteria,
  EmploymentPage,
  ContractStatus,
  ContractType,
  EmploymentType,
} from "@/api-gateway/employment.types";

import styles from "./Employment.module.css";

export default function EmploymentPage() {
  const [contracts, setContracts] = useState<EmploymentContractResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [filters, setFilters] = useState<EmploymentSearchCriteria>({});

  async function loadContracts() {
    try {
      setLoading(true);
      setError("");

      const data: EmploymentPage = await getEmploymentContracts(
        page,
        20,
        filters
      );

      setContracts(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      console.error("Failed to load employment contracts:", error);
      setError("Failed to load employment contracts.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadContracts();
  }, [page, filters]);

  function handleFilterChange(
    name: keyof EmploymentSearchCriteria,
    value: string
  ) {
    setPage(0);

    setFilters((previous) => ({
      ...previous,
      [name]: value || undefined,
    }));
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employment Contracts</h1>
          <p>Manage employee employment contracts.</p>
        </div>

        <Link href="/employment/new" className={styles.addButton}>
          + Create Contract
        </Link>
      </div>

      {/* Filters */}
      <div className={styles.filters}>
        <select
          value={filters.status ?? ""}
          onChange={(e) => handleFilterChange("status", e.target.value)}
        >
          <option value="">All Statuses</option>
          <option value="DRAFT">Draft</option>
          <option value="ACTIVE">Active</option>
          <option value="EXPIRED">Expired</option>
          <option value="TERMINATED">Terminated</option>
          <option value="RENEWED">Renewed</option>
        </select>

        <select
          value={filters.contractType ?? ""}
          onChange={(e) =>
            handleFilterChange("contractType", e.target.value)
          }
        >
          <option value="">All Contract Types</option>
          <option value="PERMANENT">Permanent</option>
          <option value="FIXED_TERM">Fixed Term</option>
          <option value="TEMPORARY">Temporary</option>
          <option value="INTERNSHIP">Internship</option>
        </select>

        <select
          value={filters.employmentType ?? ""}
          onChange={(e) =>
            handleFilterChange("employmentType", e.target.value)
          }
        >
          <option value="">All Employment Types</option>
          <option value="FULL_TIME">Full Time</option>
          <option value="PART_TIME">Part Time</option>
          <option value="CONTRACT">Contract</option>
          <option value="INTERN">Intern</option>
        </select>

        <input
          type="date"
          value={filters.startDate ?? ""}
          onChange={(e) => handleFilterChange("startDate", e.target.value)}
          aria-label="Start date"
        />

        <input
          type="date"
          value={filters.endDate ?? ""}
          onChange={(e) => handleFilterChange("endDate", e.target.value)}
          aria-label="End date"
        />

        <button
          type="button"
          onClick={() => {
            setFilters({});
            setPage(0);
          }}
          className={styles.clearButton}
        >
          Clear Filters
        </button>
      </div>

      {/* Table */}
      {loading ? (
        <p>Loading employment contracts...</p>
      ) : error ? (
        <p className={styles.error}>{error}</p>
      ) : contracts.length === 0 ? (
        <p className={styles.empty}>No employment contracts found.</p>
      ) : (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Contract Number</th>
                <th>Employee</th>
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
                  <td>
                    {contract.employeeName}
                    <small>{contract.employeeCode}</small>
                  </td>
                  <td>{contract.contractType.replace("_", " ")}</td>
                  <td>{contract.employmentType.replace("_", " ")}</td>
                  <td>{contract.startDate}</td>
                  <td>{contract.endDate ?? "—"}</td>
                  <td>
                    <span
                      className={`${styles.status} ${
                        styles[contract.status.toLowerCase()] ?? ""
                      }`}
                    >
                      {contract.status.replace("_", " ")}
                    </span>
                  </td>
                  <td>
                    <Link href={`/employment/${contract.id}`}>
                      View
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Pagination */}
      {!loading && totalPages > 1 && (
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
      )}
    </div>
  );
}