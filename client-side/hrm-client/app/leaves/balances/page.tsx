"use client";

import { useState } from "react";

import { getEmployeeLeaveBalances } from "@/api-gateway/leave.api";
import { getEmployees } from "@/api-gateway/employee.api";

import type { LeaveBalanceResponse } from "@/api-gateway/leave.types";

import styles from "./LeaveBalances.module.css";

interface EmployeeOption {
  id: string;
  employeeCode: string;
  firstName: string;
  lastName: string;
}

export default function LeaveBalancesPage() {
  const [employees, setEmployees] = useState<EmployeeOption[]>([]);
  const [balances, setBalances] = useState<LeaveBalanceResponse[]>([]);

  const [employeeId, setEmployeeId] = useState("");
  const [year, setYear] = useState(new Date().getFullYear());

  const [loadingEmployees, setLoadingEmployees] = useState(true);
  const [loadingBalances, setLoadingBalances] = useState(false);
  const [error, setError] = useState("");

  // Load employees when the page opens.
  async function loadEmployees() {
    try {
      const data = await getEmployees();

      setEmployees(data);
    } catch (error) {
      console.error("Failed to load employees:", error);
      setError("Unable to load employees.");
    } finally {
      setLoadingEmployees(false);
    }
  }

  // Load employee leave balances.
  async function loadBalances() {
    if (!employeeId) {
      setError("Please select an employee.");
      return;
    }

    try {
      setLoadingBalances(true);
      setError("");

      const data = await getEmployeeLeaveBalances(employeeId, year);

      setBalances(data);
    } catch (error) {
      console.error("Failed to load leave balances:", error);
      setError("Unable to load leave balances.");
    } finally {
      setLoadingBalances(false);
    }
  }

  // Load employees once.
  useState(() => {
    loadEmployees();
  });

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Employee Leave Balances</h1>
      </div>

      <div className={styles.filters}>
        <div>
          <label htmlFor="employeeId">Employee</label>

          <select
            id="employeeId"
            value={employeeId}
            onChange={(event) => setEmployeeId(event.target.value)}
          >
            <option value="">Select Employee</option>

            {employees.map((employee) => (
              <option key={employee.id} value={employee.id}>
                {employee.employeeCode} - {employee.firstName}{" "}
                {employee.lastName}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label htmlFor="year">Year</label>

          <input
            id="year"
            type="number"
            value={year}
            onChange={(event) => setYear(Number(event.target.value))}
          />
        </div>

        <button
          onClick={loadBalances}
          disabled={loadingBalances || loadingEmployees}
        >
          {loadingBalances ? "Loading..." : "View Balances"}
        </button>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      {balances.length > 0 && (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Leave Type</th>
                <th>Entitled Days</th>
                <th>Used Days</th>
                <th>Remaining Days</th>
              </tr>
            </thead>

            <tbody>
              {balances.map((balance) => (
                <tr key={balance.id}>
                  <td>{balance.leaveTypeName}</td>
                  <td>{balance.entitledDays}</td>
                  <td>{balance.usedDays}</td>
                  <td>{balance.remainingDays}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {!loadingBalances && employeeId && balances.length === 0 && !error && (
        <p>No leave balances found for this employee and year.</p>
      )}
    </div>
  );
}