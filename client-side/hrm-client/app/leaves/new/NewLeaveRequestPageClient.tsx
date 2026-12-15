"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { getEmployees } from "@/api-gateway/employee.api";
import { createLeaveRequest, getLeaveTypes } from "@/api-gateway/leave.api";

import type { LeaveTypeResponse } from "@/api-gateway/leave.types";

import styles from "./LeaveForm.module.css";

interface EmployeeOption {
  id: string;
  employeeCode: string;
  firstName: string;
  lastName: string;
}

export default function NewLeaveRequestPage() {
  const router = useRouter();

  const [employees, setEmployees] = useState<EmployeeOption[]>([]);
  const [leaveTypes, setLeaveTypes] = useState<LeaveTypeResponse[]>([]);

  const [formData, setFormData] = useState({
    employeeId: "",
    leaveTypeId: "",
    startDate: "",
    endDate: "",
    reason: "",
  });

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadFormData() {
      try {
        setLoading(true);

        const [employeeData, leaveTypeData] = await Promise.all([
          getEmployees(),
          getLeaveTypes(),
        ]);

        setEmployees(employeeData);

        setLeaveTypes(leaveTypeData.filter((type) => type.active));
      } catch (error) {
        console.error("Failed to load form data:", error);
        setError("Unable to load employees or leave types.");
      } finally {
        setLoading(false);
      }
    }

    loadFormData();
  }, []);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setError("");

    if (formData.endDate < formData.startDate) {
      setError("End date cannot be before start date.");
      return;
    }

    try {
      setSubmitting(true);

      await createLeaveRequest(formData);

      router.push("/leaves");
    } catch (error) {
      console.error("Failed to create leave request:", error);
      setError("Unable to submit leave request. Please try again.");
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Loading form...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>New Leave Request</h1>
        <Link href="/leaves">Back to Leave Requests</Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="employeeId">Employee</label>

          <select
            id="employeeId"
            name="employeeId"
            value={formData.employeeId}
            onChange={handleChange}
            required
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

        <div className={styles.formGroup}>
          <label htmlFor="leaveTypeId">Leave Type</label>

          <select
            id="leaveTypeId"
            name="leaveTypeId"
            value={formData.leaveTypeId}
            onChange={handleChange}
            required
          >
            <option value="">Select Leave Type</option>

            {leaveTypes.map((type) => (
              <option key={type.id} value={type.id}>
                {type.name} ({type.paid ? "Paid" : "Unpaid"})
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="startDate">Start Date</label>

          <input
            id="startDate"
            type="date"
            name="startDate"
            value={formData.startDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="endDate">End Date</label>

          <input
            id="endDate"
            type="date"
            name="endDate"
            value={formData.endDate}
            onChange={handleChange}
            min={formData.startDate || undefined}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="reason">Reason</label>

          <textarea
            id="reason"
            name="reason"
            value={formData.reason}
            onChange={handleChange}
            maxLength={1000}
            rows={5}
            required
          />
        </div>

        <button type="submit" disabled={submitting}>
          {submitting ? "Submitting..." : "Submit Leave Request"}
        </button>
      </form>
    </div>
  );
}