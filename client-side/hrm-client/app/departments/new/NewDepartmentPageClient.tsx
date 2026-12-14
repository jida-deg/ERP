"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { createDepartment, getDepartments } from "@/api-gateway/department.api";

import type {
  DepartmentPage,
  DepartmentRequest,
  DepartmentResponse,
} from "@/api-gateway/department.types";

import styles from "./DepartmentForm.module.css";

export default function NewDepartmentPage() {
  const router = useRouter();

  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [formData, setFormData] = useState<DepartmentRequest>({
    departmentCode: "",
    name: "",
    description: "",
    parentDepartmentId: null,
  });

  useEffect(() => {
    async function loadDepartments() {
      try {
        const result: DepartmentPage = await getDepartments(0, 100);
        setDepartments(result.content);
      } catch (err) {
        console.error("Failed to load parent departments:", err);
        setError("Unable to load parent departments.");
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

      await createDepartment({
        ...formData,
        parentDepartmentId: formData.parentDepartmentId || null,
      });

      router.push("/departments");
      router.refresh();
    } catch (err) {
      console.error("Failed to create department:", err);
      setError("Failed to create department. Check the entered information.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className={styles.container}>
      <div className={styles.header}>
        <h1>Create Department</h1>
        <Link href="/departments">Back to Departments</Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="departmentCode">Department Code</label>
          <input
            id="departmentCode"
            name="departmentCode"
            value={formData.departmentCode}
            onChange={handleChange}
            maxLength={30}
            required
          />
        </div>

        <div className={styles.formGroup}>
          <label htmlFor="name">Department Name</label>
          <input
            id="name"
            name="name"
            value={formData.name}
            onChange={handleChange}
            maxLength={100}
            required
          />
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

        <div className={styles.formGroup}>
          <label htmlFor="parentDepartmentId">Parent Department</label>
          <select
            id="parentDepartmentId"
            name="parentDepartmentId"
            value={formData.parentDepartmentId ?? ""}
            onChange={handleChange}
          >
            <option value="">No Parent Department</option>

            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.actions}>
          <Link href="/departments" className={styles.cancelButton}>
            Cancel
          </Link>

          <button type="submit" disabled={loading}>
            {loading ? "Creating..." : "Create Department"}
          </button>
        </div>
      </form>
    </section>
  );
}