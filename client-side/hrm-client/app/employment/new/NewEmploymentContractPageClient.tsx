"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import {
  getEmployees,
  type EmployeeResponse,
} from "@/api-gateway/employee.api";
import { createEmploymentContract } from "@/api-gateway/employment.api";

import type {
  ContractType,
  EmploymentContractRequest,
  EmploymentType,
} from "@/api-gateway/employment.types";

import styles from "../EmploymentForm.module.css";

interface EmploymentFormState {
  employeeId: string;
  contractNumber: string;
  contractType: ContractType | "";
  employmentType: EmploymentType | "";
  startDate: string;
  endDate: string;
  probationStartDate: string;
  probationEndDate: string;
  basicSalary: string;
  currency: string;
  jobDescription: string;
  termsAndConditions: string;
}

const contractTypes: ContractType[] = [
  "PERMANENT",
  "FIXED_TERM",
  "TEMPORARY",
  "INTERNSHIP",
];

const employmentTypes: EmploymentType[] = [
  "FULL_TIME",
  "PART_TIME",
  "CONTRACT",
  "INTERN",
];

const initialForm: EmploymentFormState = {
  employeeId: "",
  contractNumber: "",
  contractType: "",
  employmentType: "",
  startDate: "",
  endDate: "",
  probationStartDate: "",
  probationEndDate: "",
  basicSalary: "",
  currency: "",
  jobDescription: "",
  termsAndConditions: "",
};

export default function NewEmploymentContractPageClient() {
  const router = useRouter();

  const [employees, setEmployees] = useState<EmployeeResponse[]>([]);
  const [form, setForm] = useState(initialForm);
  const [loadingEmployees, setLoadingEmployees] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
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

    loadEmployees();
  }, []);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");

    if (!form.contractType || !form.employmentType) {
      setError("Select a contract type and employment type.");
      return;
    }

    if (form.endDate && form.endDate < form.startDate) {
      setError("Contract end date cannot be before the start date.");
      return;
    }

    if (form.probationEndDate && !form.probationStartDate) {
      setError("Probation start date is required when an end date is provided.");
      return;
    }

    if (
      form.probationStartDate &&
      form.probationStartDate < form.startDate
    ) {
      setError("Probation cannot start before the contract.");
      return;
    }

    if (
      form.probationStartDate &&
      form.probationEndDate &&
      form.probationEndDate < form.probationStartDate
    ) {
      setError("Probation end date cannot be before probation start date.");
      return;
    }

    if (
      form.endDate &&
      form.probationEndDate &&
      form.probationEndDate > form.endDate
    ) {
      setError("Probation cannot end after the contract.");
      return;
    }

    const request: EmploymentContractRequest = {
      employeeId: form.employeeId,
      contractNumber: form.contractNumber.trim(),
      contractType: form.contractType,
      employmentType: form.employmentType,
      startDate: form.startDate,
      endDate: form.endDate || null,
      probationStartDate: form.probationStartDate || null,
      probationEndDate: form.probationEndDate || null,
      basicSalary: form.basicSalary ? Number(form.basicSalary) : null,
      currency: form.currency.trim().toUpperCase(),
      jobDescription: form.jobDescription.trim(),
      termsAndConditions: form.termsAndConditions.trim(),
    };

    try {
      setSaving(true);
      await createEmploymentContract(request);
      router.push("/employment");
      router.refresh();
    } catch (error) {
      console.error("Failed to create employment contract:", error);
      setError("Failed to create employment contract. Check your information.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Create Employment Contract</h1>
        <p>Enter the employee and contract details.</p>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.field}>
          <label htmlFor="employeeId">Employee</label>
          <select
            id="employeeId"
            name="employeeId"
            value={form.employeeId}
            onChange={handleChange}
            required
            disabled={loadingEmployees || employees.length === 0}
          >
            <option value="">
              {loadingEmployees
                ? "Loading employees..."
                : employees.length === 0
                  ? "No employees available"
                  : "Select Employee"}
            </option>
            {employees.map((employee) => (
              <option key={employee.id} value={employee.id}>
                {employee.employeeCode} - {employee.firstName}{" "}
                {employee.lastName}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="contractNumber">Contract Number</label>
          <input
            id="contractNumber"
            name="contractNumber"
            value={form.contractNumber}
            onChange={handleChange}
            maxLength={50}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="contractType">Contract Type</label>
          <select
            id="contractType"
            name="contractType"
            value={form.contractType}
            onChange={handleChange}
            required
          >
            <option value="">Select Contract Type</option>
            {contractTypes.map((type) => (
              <option key={type} value={type}>
                {type.replace("_", " ")}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="employmentType">Employment Type</label>
          <select
            id="employmentType"
            name="employmentType"
            value={form.employmentType}
            onChange={handleChange}
            required
          >
            <option value="">Select Employment Type</option>
            {employmentTypes.map((type) => (
              <option key={type} value={type}>
                {type.replace("_", " ")}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="startDate">Start Date</label>
          <input
            id="startDate"
            name="startDate"
            type="date"
            value={form.startDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="endDate">End Date</label>
          <input
            id="endDate"
            name="endDate"
            type="date"
            value={form.endDate}
            onChange={handleChange}
            min={form.startDate || undefined}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="probationStartDate">Probation Start Date</label>
          <input
            id="probationStartDate"
            name="probationStartDate"
            type="date"
            value={form.probationStartDate}
            onChange={handleChange}
            min={form.startDate || undefined}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="probationEndDate">Probation End Date</label>
          <input
            id="probationEndDate"
            name="probationEndDate"
            type="date"
            value={form.probationEndDate}
            onChange={handleChange}
            min={form.probationStartDate || form.startDate || undefined}
            max={form.endDate || undefined}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="basicSalary">Basic Salary</label>
          <input
            id="basicSalary"
            name="basicSalary"
            type="number"
            value={form.basicSalary}
            onChange={handleChange}
            min="0"
            step="0.01"
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="currency">Currency (3 characters)</label>
          <input
            id="currency"
            name="currency"
            value={form.currency}
            onChange={handleChange}
            minLength={3}
            maxLength={3}
            required
          />
        </div>

        <div className={styles.fieldFull}>
          <label htmlFor="jobDescription">Job Description</label>
          <textarea
            id="jobDescription"
            name="jobDescription"
            value={form.jobDescription}
            onChange={handleChange}
            maxLength={10000}
            rows={5}
          />
        </div>

        <div className={styles.fieldFull}>
          <label htmlFor="termsAndConditions">Terms and Conditions</label>
          <textarea
            id="termsAndConditions"
            name="termsAndConditions"
            value={form.termsAndConditions}
            onChange={handleChange}
            maxLength={10000}
            rows={5}
          />
        </div>

        <div className={styles.actions}>
          <button
            type="submit"
            disabled={saving || loadingEmployees || employees.length === 0}
          >
            {saving ? "Creating..." : "Create Contract"}
          </button>
          <Link href="/employment" className={styles.cancelButton}>
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}
