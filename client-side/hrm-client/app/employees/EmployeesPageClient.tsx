"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import {
  getEmployees,
  type EmployeeResponse,
} from "@/api-gateway/employee.api";

import styles from "./Employees.module.css";

export default function EmployeesPageClient() {
  const [employees, setEmployees] = useState<EmployeeResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    async function loadEmployees() {
      try {
        const data = await getEmployees();
        if (active) {
          setEmployees(data);
          setError("");
        }
      } catch (loadError) {
        console.error("Failed to load employees:", loadError);
        if (active) {
          setError("Unable to load employees.");
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    loadEmployees();

    return () => {
      active = false;
    };
  }, []);

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employees</h1>
          <p>Manage your organization&apos;s employees.</p>
        </div>

        <Link href="/employees/new" className={styles.addButton}>
          Add Employee
        </Link>
      </div>

      {loading && <p className={styles.message}>Loading employees...</p>}

      {error && <p className={styles.error}>{error}</p>}

      {!loading && !error && (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Employee Code</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Hire Date</th>
                <th>Status</th>
                <th>Employment Type</th>
              </tr>
            </thead>
            <tbody>
              {employees.length === 0 ? (
                <tr>
                  <td colSpan={7} className={styles.empty}>
                    No employees found.
                  </td>
                </tr>
              ) : (
                employees.map((employee) => (
                  <tr key={employee.id}>
                    <td>{employee.employeeCode}</td>
                    <td>
                      {employee.firstName} {employee.lastName}
                    </td>
                    <td>{employee.email}</td>
                    <td>{employee.phoneNumber || "—"}</td>
                    <td>{employee.hireDate}</td>
                    <td>
                      <span className={styles.status}>
                        {employee.employmentStatus}
                      </span>
                    </td>
                    <td>{employee.employmentType}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
