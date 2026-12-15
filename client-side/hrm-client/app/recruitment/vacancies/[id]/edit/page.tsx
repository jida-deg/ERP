"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import {
  getVacancyById,
  updateVacancy,
} from "@/api-gateway/recruitment.api";

import { getDepartments } from "@/api-gateway/department.api";
import { getPositions } from "@/api-gateway/position.api";

import type { JobVacancyRequest, JobVacancyResponse } from "@/api-gateway/recruitment.types";
import type { DepartmentResponse } from "@/api-gateway/department.types";
import type { PositionResponse } from "@/api-gateway/position.types";

// import styles from "../../../Recruitment.module.css";
import styles from "./EditVacancy.module.css";
export default function EditVacancyPage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();

  const [vacancy, setVacancy] = useState<JobVacancyResponse | null>(null);
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [positions, setPositions] = useState<PositionResponse[]>([]);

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

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        setLoading(true);

        const [vacancyData, departmentPage, positionPage] =
          await Promise.all([
            getVacancyById(id),
            getDepartments(0, 100),
            getPositions(0, 100),
          ]);

        setVacancy(vacancyData);
        setDepartments(departmentPage.content);
        setPositions(positionPage.content);

        setForm({
          vacancyCode: vacancyData.vacancyCode,
          title: vacancyData.title,
          description: vacancyData.description,
          departmentId: vacancyData.departmentId,
          positionId: vacancyData.positionId,
          employmentType: vacancyData.employmentType,
          location: vacancyData.location,
          numberOfPositions: vacancyData.numberOfPositions,
          minimumSalary: vacancyData.minimumSalary,
          maximumSalary: vacancyData.maximumSalary,
          currency: vacancyData.currency,
          applicationDeadline: vacancyData.applicationDeadline,
        });
      } catch {
        setError("Failed to load vacancy information.");
      } finally {
        setLoading(false);
      }
    }

    loadData();
  }, [id]);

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

      await updateVacancy(id, {
        ...form,
        positionId: form.positionId || null,
      });

      router.push(`/recruitment/vacancies/${id}`);
      router.refresh();
    } catch {
      setError("Failed to update vacancy. Please check your information.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading vacancy...</p>;
  }

  if (!vacancy) {
    return <p className={styles.error}>{error || "Vacancy not found."}</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Edit Job Vacancy</h1>
          <p>{vacancy.vacancyCode}</p>
        </div>

        <Link
          href={`/recruitment/vacancies/${id}`}
          className={styles.actionLink}
        >
          Back to Details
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
            rows={5}
            required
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
          Position
          <select
            name="positionId"
            value={form.positionId ?? ""}
            onChange={handleChange}
          >
            <option value="">No specific position</option>
            {positions
              .filter((position) => position.departmentId === form.departmentId)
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
            {saving ? "Updating..." : "Update Vacancy"}
          </button>

          <Link href={`/recruitment/vacancies/${id}`}>
            Cancel
          </Link>
        </div>
      </form>
    </div>
  );
}