"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";

import { getPositionById, deletePosition } from "@/api-gateway/position.api";
import type { PositionResponse } from "@/api-gateway/position.types";

import styles from "./PositionDetails.module.css";

export default function PositionDetailsPageClient() {
  const params = useParams<{ id: string }>();
  const router = useRouter();

  const [position, setPosition] = useState<PositionResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadPosition() {
      const isValidId =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(
          params.id
        );

      if (!isValidId) {
        setError("Invalid position ID.");
        setLoading(false);
        return;
      }

      try {
        const response = await getPositionById(params.id);
        setPosition(response);
      } catch (err) {
        console.error("Failed to load position:", err);
        setError("Unable to load position details.");
      } finally {
        setLoading(false);
      }
    }

    loadPosition();
  }, [params.id]);

  async function handleDelete() {
    const confirmed = window.confirm(
      "Are you sure you want to delete this position?"
    );

    if (!confirmed) return;

    try {
      await deletePosition(params.id);
      router.push("/positions");
      router.refresh();
    } catch (err) {
      console.error("Failed to delete position:", err);
      setError("Unable to delete position.");
    }
  }

  if (loading) {
    return <p className={styles.message}>Loading position...</p>;
  }

  if (error || !position) {
    return (
      <p className={styles.error}>
        {error || "Position not found."}
      </p>
    );
  }

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Position Details</h1>
          <p>View organizational position information.</p>
        </div>

        <Link href="/positions">Back to Positions</Link>
      </div>

      <div className={styles.card}>
        <div className={styles.detail}>
          <span>Position Code</span>
          <strong>{position.positionCode}</strong>
        </div>

        <div className={styles.detail}>
          <span>Position Title</span>
          <strong>{position.title}</strong>
        </div>

        <div className={styles.detail}>
          <span>Department</span>
          <strong>{position.departmentName}</strong>
        </div>

        <div className={styles.detail}>
          <span>Status</span>
          <strong>{position.status}</strong>
        </div>

        <div className={styles.detail}>
          <span>Description</span>
          <strong>{position.description || "No description"}</strong>
        </div>

        <div className={styles.detail}>
          <span>Created At</span>
          <strong>
            {new Date(position.createdAt).toLocaleString()}
          </strong>
        </div>

        <div className={styles.detail}>
          <span>Updated At</span>
          <strong>
            {new Date(position.updatedAt).toLocaleString()}
          </strong>
        </div>

        <div className={styles.actions}>
          <Link
            href={`/positions/${position.id}/edit`}
            className={styles.editButton}
          >
            Edit Position
          </Link>

          <button
            type="button"
            onClick={handleDelete}
            className={styles.deleteButton}
          >
            Delete Position
          </button>
        </div>
      </div>
    </div>
  );
}
