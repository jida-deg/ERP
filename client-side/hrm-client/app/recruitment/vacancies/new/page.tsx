"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { createVacancy } from "@/api-gateway/recruitment.api";
import { getDepartments } from "@/api-gateway/department.api";
import { getPositions } from "@/api-gateway/position.api";

import type { DepartmentResponse } from "@/api-gateway/department.types";
import type { PositionResponse } from "@/api-gateway/position.types";
import type { EmploymentType } from "@/api-gateway/employment.types";
import type { JobVacancyRequest } from "@/api-gateway/recruitment.types";

import styles from "../../Recruitment.module.css";

export default function NewVacancyPage() {
  const router = useRouter();

  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [positions, setPositions] = useState<PositionResponse[]>([]);

  const [loadingOptions, setLoadingOptions] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const [form, setForm] = useState<JobVacancyRequest>({
    vacancyCode: "",
    title: "",
    description: "",
    departmentId: "",
    positionId: null,
    employmentType: "FULL_TIME",
    location: "",
    numberOfPositions: 1,
    minimumSalary: null,
    maximumSalary: null,
    currency: "ETB",
    applicationDeadline: "",
  });

  useEffect(() => {
    async function loadOptions() {
      try {
        const [departmentPage, positionPage] = await Promise.all([
          getDepartments(0, 100),
          getPositions(0, 100),
        ]);

        setDepartments(departmentPage.content);
        setPositions(positionPage.content);
      } catch {
        setError("Failed to load departments and positions.");
      } finally {
        setLoadingOptions(false);
      }
    }

    loadOptions();
  }, []);

  function handleChange(
    event: React.ChangeEvent<
      HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
    >
  ) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]:
        name === "numberOfPositions"
          ? Number(value)
          : name === "minimumSalary" || name === "maximumSalary"
            ? value === ""
              ? null
              : Number(value)
            : value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setSaving(true);
      setError("");

      await createVacancy({
        ...form,
        positionId: form.positionId || null,
      });

      router.push("/recruitment/vacancies");
      router.refresh();
    } catch {
      setError("Failed to create vacancy. Check your information and try again.");
    } finally {
      setSaving(false);
    }
  }

  if (loadingOptions) {
    return <p className={styles.message}>Loading form options...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Create Job Vacancy</h1>
          <p>Enter the details of the new job opportunity.</p>
        </div>

        <Link
          href="/recruitment/vacancies"
          className={styles.actionLink}
        >
          Back to Vacancies
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <label>
          Vacancy Code
          <input
            name="vacancyCode"
            value={form.vacancyCode}
            onChange={handleChange}
            maxLength={50}
            required
          />
        </label>

        <label>
          Job Title
          <input
            name="title"
            value={form.title}
            onChange={handleChange}
            maxLength={150}
            required
          />
        </label>

        <label>
          Description
          <textarea
            name="description"
            value={form.description}
            onChange={handleChange}
            required
            rows={5}
          />
        </label>

        <label>
          Department
          <select
            name="departmentId"
            value={form.departmentId}
            onChange={handleChange}
            required
          >
            <option value="">Select Department</option>

            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </select>
        </label>

        <label>
          Position (Optional)
          <select
            name="positionId"
            value={form.positionId ?? ""}
            onChange={handleChange}
          >
            <option value="">No specific position</option>

            {positions
              .filter(
                (position) =>
                  position.departmentId === form.departmentId
              )
              .map((position) => (
                <option key={position.id} value={position.id}>
                  {position.title}
                </option>
              ))}
          </select>
        </label>

        <label>
          Employment Type
          <select
            name="employmentType"
            value={form.employmentType}
            onChange={handleChange}
            required
          >
            <option value="FULL_TIME">Full Time</option>
            <option value="PART_TIME">Part Time</option>
            <option value="CONTRACT">Contract</option>
            <option value="INTERN">Intern</option>
          </select>
        </label>

        <label>
          Location
          <input
            name="location"
            value={form.location}
            onChange={handleChange}
            maxLength={150}
            required
          />
        </label>

        <label>
          Number of Positions
          <input
            type="number"
            name="numberOfPositions"
            value={form.numberOfPositions}
            onChange={handleChange}
            min={1}
            required
          />
        </label>

        <label>
          Minimum Salary
          <input
            type="number"
            name="minimumSalary"
            value={form.minimumSalary ?? ""}
            onChange={handleChange}
            min={0}
            step="0.01"
          />
        </label>

        <label>
          Maximum Salary
          <input
            type="number"
            name="maximumSalary"
            value={form.maximumSalary ?? ""}
            onChange={handleChange}
            min={0}
            step="0.01"
          />
        </label>

        <label>
          Currency
          <input
            name="currency"
            value={form.currency}
            onChange={handleChange}
            minLength={3}
            maxLength={3}
            required
          />
        </label>

        <label>
          Application Deadline
          <input
            type="date"
            name="applicationDeadline"
            value={form.applicationDeadline}
            onChange={handleChange}
            min={new Date().toLocaleDateString("en-CA")}
            required
          />
        </label>

        <div className={styles.formActions}>
          <button type="submit" disabled={saving}>
            {saving ? "Creating..." : "Create Vacancy"}
          </button>

          <Link href="/recruitment/vacancies">
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}