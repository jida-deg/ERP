"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { createPosition } from "@/api-gateway/position.api";
import { getDepartments } from "@/api-gateway/department.api";

import type { DepartmentResponse } from "@/api-gateway/department.types";
import type { PositionRequest } from "@/api-gateway/position.types";

import styles from "./PositionForm.module.css";

export default function NewPositionPage() {
  const router = useRouter();

  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);

  const [formData, setFormData] = useState<PositionRequest>({
    positionCode: "",
    title: "",
    description: "",
    departmentId: "",
  });

  const [loading, setLoading] = useState(false);
  const [loadingDepartments, setLoadingDepartments] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadDepartments() {
      try {
        const response = await getDepartments(0, 100);
        setDepartments(response.content);
      } catch (err) {
        console.error("Failed to load departments:", err);
        setError("Unable to load departments.");
      } finally {
        setLoadingDepartments(false);
      }
    }

    loadDepartments();
  }, []);

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    try {
      setLoading(true);
      setError("");

      await createPosition(formData);

      router.push("/positions");
      router.refresh();
    } catch (err) {
      console.error("Failed to create position:", err);
      setError("Unable to create position. Please check your information.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Create Position</h1>
        <Link href="/positions">Back to Positions</Link>
      </div>

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="positionCode">Position Code</label>
          <input
            id="positionCode"
            name="positionCode"
            type="text"
            value={formData.positionCode}
            onChange={handleChange}
            maxLength={30}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="title">Position Title</label>
          <input
            id="title"
            name="title"
            type="text"
            value={formData.title}
            onChange={handleChange}
            maxLength={100}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="departmentId">Department</label>

          <select
            id="departmentId"
            name="departmentId"
            value={formData.departmentId}
            onChange={handleChange}
            required
            disabled={loadingDepartments}
          >
            <option value="">
              {loadingDepartments
                ? "Loading departments..."
                : "Select Department"}
            </option>

            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            name="description"
            value={formData.description}
            onChange={handleChange}
            maxLength={500}
            rows={4}
          />
        </div>

        {error && <p className={styles.error}>{error}</p>}

        <button
          type="submit"
          disabled={loading || loadingDepartments || departments.length === 0}
        >
          {loading ? "Saving..." : "Create Position"}
        </button>
      </form>
    </div>
  );
}