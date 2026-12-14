"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import {
  getPositionById,
  updatePosition,
} from "@/api-gateway/position.api";

import { getDepartments } from "@/api-gateway/department.api";

import type { PositionRequest } from "@/api-gateway/position.types";
import type { DepartmentResponse } from "@/api-gateway/department.types";

import styles from "./EditPosition.module.css";

export default function EditPositionPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();

  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);

  const [formData, setFormData] = useState<PositionRequest>({
    positionCode: "",
    title: "",
    description: "",
    departmentId: "",
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadData() {
      try {
        const [position, departmentPage] = await Promise.all([
          getPositionById(params.id),
          getDepartments(0, 100),
        ]);

        setFormData({
          positionCode: position.positionCode,
          title: position.title,
          description: position.description ?? "",
          departmentId: position.departmentId,
        });

        setDepartments(departmentPage.content);
      } catch (err) {
        console.error("Failed to load position:", err);
        setError("Unable to load position information.");
      } finally {
        setLoading(false);
      }
    }

    loadData();
  }, [params.id]);

  function handleChange(
    event: React.ChangeEvent<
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

      await updatePosition(params.id, formData);

      router.push(`/positions/${params.id}`);
      router.refresh();
    } catch (err) {
      console.error("Failed to update position:", err);
      setError("Unable to update position.");
    } finally {
      setSaving(false);
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading position...</p>;
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Edit Position</h1>

        <Link href={`/positions/${params.id}`}>
          Back to Details
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <form onSubmit={handleSubmit} className={styles.form}>
        <div className={styles.formGroup}>
          <label htmlFor="positionCode">Position Code</label>

          <input
            id="positionCode"
            name="positionCode"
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
          >
            <option value="">Select Department</option>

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

        <button type="submit" disabled={saving}>
          {saving ? "Updating..." : "Update Position"}
        </button>
      </form>
    </div>
  );
}