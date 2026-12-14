"use client";

import {
  useEffect,
  useState,
  type ChangeEvent,
  type FormEvent,
} from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import {
  getDepartmentById,
  getDepartments,
  updateDepartment,
  deleteDepartment,
  updateDepartmentStatus,
} from "@/api-gateway/department.api";

import type {
  DepartmentRequest,
  DepartmentResponse,
} from "@/api-gateway/department.types";

import styles from "./EditDepartment.module.css";

export default function EditDepartmentPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  const id = params.id;

  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [department, setDepartment] =
    useState<DepartmentResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState("");

  const [formData, setFormData] = useState<DepartmentRequest>({
    departmentCode: "",
    name: "",
    description: "",
    parentDepartmentId: null,
  });

  useEffect(() => {
    async function loadData() {
      try {
        const [department, departmentPage] = await Promise.all([
          getDepartmentById(id),
          getDepartments(0, 100),
        ]);

        setDepartment(department);
        setFormData({
          departmentCode: department.departmentCode,
          name: department.name,
          description: department.description ?? "",
          parentDepartmentId: department.parentDepartmentId,
        });

        // A department cannot be its own parent.
        setDepartments(
          departmentPage.content.filter(
            (item) => item.id !== department.id
          )
        );
      } catch (err) {
        console.error("Failed to load department:", err);
        setError("Unable to load department information.");
      } finally {
        setLoading(false);
      }
    }

    if (id) {
      loadData();
    }
  }, [id]);

  function handleChange(
    event: ChangeEvent<
      HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement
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

    try {
      setSaving(true);
      setError("");

      await updateDepartment(id, {
        ...formData,
        parentDepartmentId: formData.parentDepartmentId || null,
      });

      router.push(`/departments/${id}`);
      router.refresh();
    } catch (err) {
      console.error("Failed to update department:", err);
      setError("Unable to update department.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p>Loading department...</p>;
  }

  if (!department) {
    return <p className={styles.error}>{error || "Department not found."}</p>;
  }

async function handleStatusChange() {
  if (!department) return;

  try {
    setSaving(true);
    setError("");

    const updatedDepartment = await updateDepartmentStatus(
      department.id,
      department.status !== "ACTIVE"
    );

    setDepartment(updatedDepartment);
  } catch (err) {
    console.error("Failed to update department status:", err);
    setError("Unable to update department status.");
  } finally {
    setSaving(false);
  }
  }

  async function handleDelete() {
    if (!department) return;

    const confirmed = window.confirm(
      `Delete department "${department.name}"? This action cannot be undone.`
    );
    if (!confirmed) return;

    try {
      setDeleting(true);
      setError("");
      await deleteDepartment(department.id);
      router.push("/departments");
      router.refresh();
    } catch (err) {
      console.error("Failed to delete department:", err);
      setError("Unable to delete department.");
    } finally {
      setDeleting(false);
    }
  }

  return (
    <section className={styles.container}>
      <div className={styles.header}>
        <h1>Edit Department</h1>
        <Link href={`/departments/${id}`}>Back to Details</Link>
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
            value={formData.description ?? ""}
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
          <Link href={`/departments/${id}`} className={styles.cancelButton}>
            Cancel
          </Link>

          <button type="submit" disabled={saving}>
            {saving ? "Updating..." : "Update Department"}
          </button>
        </div>
        <div>
          <span>Department Status: </span>
          <strong>{department.status}</strong>
        </div>

        <button
          type="button"
          onClick={handleStatusChange}
          className={styles.statusButton}
          disabled={saving}
        >
          {department.status === "ACTIVE"
            ? "Deactivate Department"
            : "Activate Department"}
        </button>

        <button
          type="button"
          onClick={handleDelete}
          className={styles.deleteButton}
          disabled={saving || deleting}
        >
          {deleting ? "Deleting..." : "Delete Department"}
        </button>
      </form>
    </section>
  );
}