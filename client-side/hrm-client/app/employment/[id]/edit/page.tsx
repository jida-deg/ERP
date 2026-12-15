"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import {
  getEmploymentContractById,
  updateEmploymentContract,
} from "@/api-gateway/employment.api";

import type {
  EmploymentContractRequest,
  EmploymentContractResponse,
  ContractType,
  EmploymentType,
} from "@/api-gateway/employment.types";

import styles from "../../EmploymentForm.module.css";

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

export default function EditEmploymentContractPage() {
  const params = useParams();
  const router = useRouter();
  const id = params.id as string;

  const [contract, setContract] =
    useState<EmploymentContractResponse | null>(null);

  const [form, setForm] = useState<EmploymentContractRequest | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadContract() {
      try {
        const data = await getEmploymentContractById(id);

        if (data.status !== "DRAFT") {
          setError("Only draft contracts can be edited.");
          return;
        }

        setContract(data);

        setForm({
          employeeId: data.employeeId,
          contractNumber: data.contractNumber,
          contractType: data.contractType,
          employmentType: data.employmentType,
          startDate: data.startDate,
          endDate: data.endDate ?? "",
          probationStartDate: data.probationStartDate ?? "",
          probationEndDate: data.probationEndDate ?? "",
          basicSalary: data.basicSalary,
          currency: data.currency,
          jobDescription: data.jobDescription ?? "",
          termsAndConditions: data.termsAndConditions ?? "",
        });
      } catch (error) {
        console.error("Failed to load contract:", error);
        setError("Failed to load employment contract.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadContract();
    }
  }, [id]);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) {
    if (!form) return;

    const { name, value } = event.target;

    setForm({
      ...form,
      [name]:
        name === "basicSalary"
          ? value === ""
            ? null
            : Number(value)
          : value,
    });
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    if (!form) return;

    try {
      setSaving(true);
      setError("");

      await updateEmploymentContract(id, {
        ...form,
        endDate: form.endDate || null,
        probationStartDate: form.probationStartDate || null,
        probationEndDate: form.probationEndDate || null,
      });

      router.push(`/employment/${id}`);
    } catch (error) {
      console.error("Failed to update contract:", error);
      setError("Failed to update employment contract. Check your input.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading contract...</p>;
  }

  if (!contract || !form) {
    return (
      <div className={styles.container}>
        <p className={styles.error}>
          {error || "Employment contract not found."}
        </p>

        <Link href={`/employment/${id}`} className={styles.cancelButton}>
          Back to Contract
        </Link>
      </div>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Edit Employment Contract</h1>
        <p>Contract: {contract.contractNumber}</p>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.field}>
          <label>Employee</label>
          <input
            value={`${contract.employeeName} (${contract.employeeCode})`}
            disabled
          />
        </div>

        <div className={styles.field}>
          <label>Contract Number</label>
          <input
            name="contractNumber"
            value={form.contractNumber}
            onChange={handleChange}
            maxLength={50}
            required
          />
        </div>

        <div className={styles.field}>
          <label>Contract Type</label>
          <select
            name="contractType"
            value={form.contractType}
            onChange={handleChange}
            required
          >
            {contractTypes.map((type) => (
              <option key={type} value={type}>
                {type.replace("_", " ")}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label>Employment Type</label>
          <select
            name="employmentType"
            value={form.employmentType}
            onChange={handleChange}
            required
          >
            {employmentTypes.map((type) => (
              <option key={type} value={type}>
                {type.replace("_", " ")}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label>Start Date</label>
          <input
            type="date"
            name="startDate"
            value={form.startDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label>End Date</label>
          <input
            type="date"
            name="endDate"
            value={form.endDate ?? ""}
            onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label>Probation Start Date</label>
          <input
            type="date"
            name="probationStartDate"
            value={form.probationStartDate ?? ""}
            onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label>Probation End Date</label>
          <input
            type="date"
            name="probationEndDate"
            value={form.probationEndDate ?? ""}
            onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label>Basic Salary</label>
          <input
            type="number"
            name="basicSalary"
            value={form.basicSalary ?? ""}
            onChange={handleChange}
            min="0"
            step="0.01"
          />
        </div>

        <div className={styles.field}>
          <label>Currency (3 characters)</label>
          <input
            name="currency"
            value={form.currency}
            onChange={handleChange}
            minLength={3}
            maxLength={3}
            required
          />
        </div>

        <div className={styles.fieldFull}>
          <label>Job Description</label>
          <textarea
            name="jobDescription"
            value={form.jobDescription ?? ""}
            onChange={handleChange}
            maxLength={10000}
            rows={5}
          />
        </div>

        <div className={styles.fieldFull}>
          <label>Terms and Conditions</label>
          <textarea
            name="termsAndConditions"
            value={form.termsAndConditions ?? ""}
            onChange={handleChange}
            maxLength={10000}
            rows={5}
          />
        </div>

        <div className={styles.actions}>
          <button type="submit" disabled={saving}>
            {saving ? "Saving..." : "Update Contract"}
          </button>

          <Link
            href={`/employment/${id}`}
            className={styles.cancelButton}
          >
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}