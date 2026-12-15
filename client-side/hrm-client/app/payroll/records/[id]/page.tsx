"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";

import {
  getPayrollRecordById,
  getPayrollItemsByRecord,
} from "@/api-gateway/payroll.api";

import type {
  PayrollRecordResponse,
  PayrollItemResponse,
} from "@/api-gateway/payroll.types";

import styles from "@/app/payroll/Payroll.module.css";

export default function PayrollRecordDetailsPage() {
  const params = useParams();
  const id = params.id as string;

  const [record, setRecord] =
    useState<PayrollRecordResponse | null>(null);

  const [items, setItems] = useState<PayrollItemResponse[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        const [recordData, itemData] = await Promise.all([
          getPayrollRecordById(id),
          getPayrollItemsByRecord(id),
        ]);

        setRecord(recordData);
        setItems(itemData);
      } catch {
        setError("Failed to load payroll record details.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadData();
    }
  }, [id]);

  if (loading) {
    return <p>Loading payroll record...</p>;
  }

  if (error) {
    return <p className={styles.error}>{error}</p>;
  }

  if (!record) {
    return <p>Payroll record not found.</p>;
  }

  const earnings = items.filter(
    (item) =>
      item.componentType !== "DEDUCTION"
  );

  const deductions = items.filter(
    (item) =>
      item.componentType === "DEDUCTION"
  );

  return (
    <div className={styles.container}>
      <h1>Payroll Record Details</h1>

      <div className={styles.card}>
        <h2>Employee Information</h2>

        <p>
          <strong>Employee:</strong> {record.employeeName}
        </p>

        <p>
          <strong>Employee Code:</strong> {record.employeeCode}
        </p>

        <p>
          <strong>Payroll Period:</strong> {record.periodName}
        </p>

        <p>
          <strong>Status:</strong> {record.status}
        </p>

        <p>
          <strong>Processed At:</strong>{" "}
          {record.processedAt ?? "Not processed"}
        </p>
      </div>

      <div className={styles.card}>
        <h2>Salary Summary</h2>

        <p>
          <strong>Basic Salary:</strong>{" "}
          {record.basicSalary} {record.currency}
        </p>

        <p>
          <strong>Total Earnings:</strong>{" "}
          {record.totalEarnings} {record.currency}
        </p>

        <p>
          <strong>Total Deductions:</strong>{" "}
          {record.totalDeductions} {record.currency}
        </p>

        <h2>
          Net Salary: {record.netSalary} {record.currency}
        </h2>
      </div>

      <div className={styles.tableContainer}>
        <h2>Earnings</h2>

        <table className={styles.table}>
          <thead>
            <tr>
              <th>Component</th>
              <th>Calculation Type</th>
              <th>Base Amount</th>
              <th>Rate</th>
              <th>Amount</th>
              <th>Taxable</th>
            </tr>
          </thead>

          <tbody>
            {earnings.map((item) => (
              <tr key={item.id}>
                <td>{item.componentName}</td>
                <td>{item.calculationType}</td>
                <td>{item.baseAmount ?? "-"}</td>
                <td>{item.rate ?? "-"}</td>
                <td>{item.amount}</td>
                <td>{item.taxable ? "Yes" : "No"}</td>
              </tr>
            ))}

            {earnings.length === 0 && (
              <tr>
                <td colSpan={6}>No earnings found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <div className={styles.tableContainer}>
        <h2>Deductions</h2>

        <table className={styles.table}>
          <thead>
            <tr>
              <th>Component</th>
              <th>Calculation Type</th>
              <th>Base Amount</th>
              <th>Rate</th>
              <th>Amount</th>
              <th>Taxable</th>
            </tr>
          </thead>

          <tbody>
            {deductions.map((item) => (
              <tr key={item.id}>
                <td>{item.componentName}</td>
                <td>{item.calculationType}</td>
                <td>{item.baseAmount ?? "-"}</td>
                <td>{item.rate ?? "-"}</td>
                <td>{item.amount}</td>
                <td>{item.taxable ? "Yes" : "No"}</td>
              </tr>
            ))}

            {deductions.length === 0 && (
              <tr>
                <td colSpan={6}>No deductions found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <Link href="/payroll/records" className={styles.backLink}>
        Back to Payroll Records
      </Link>
    </div>
  );
}