"use client";

import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";

import {
  getLeaveRequestById,
  decideLeaveRequest,
  cancelLeaveRequest,
} from "@/api-gateway/leave.api";

import type { LeaveRequestResponse } from "@/api-gateway/leave.types";

import styles from "./LeaveDetails.module.css";

export default function LeaveDetailsPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();

  const id = params.id;

  const [leave, setLeave] = useState<LeaveRequestResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState("");
  const [rejectionReason, setRejectionReason] = useState("");

  async function loadLeave() {
    try {
      setLoading(true);
      setError("");

      const data = await getLeaveRequestById(id);
      setLeave(data);
    } catch (error) {
      console.error("Failed to load leave request:", error);
      setError("Unable to load leave request.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadLeave();
  }, [id]);

  async function handleDecision(approved: boolean) {
    if (!approved && !rejectionReason.trim()) {
      setError("Please enter a rejection reason.");
      return;
    }

    try {
      setProcessing(true);
      setError("");

      await decideLeaveRequest(id, {
        approved,
        rejectionReason: approved ? undefined : rejectionReason,
      });

      await loadLeave();
    } catch (error) {
      console.error("Failed to process leave request:", error);
      setError("Unable to process this leave request.");
    } finally {
      setProcessing(false);
    }
  }

  async function handleCancel() {
    const confirmed = window.confirm(
      "Are you sure you want to cancel this leave request?"
    );

    if (!confirmed) return;

    try {
      setProcessing(true);
      setError("");

      await cancelLeaveRequest(id);
      await loadLeave();
    } catch (error) {
      console.error("Failed to cancel leave request:", error);
      setError("Unable to cancel this leave request.");
    } finally {
      setProcessing(false);
    }
  }

  if (loading) {
    return <p>Loading leave details...</p>;
  }

  if (error && !leave) {
    return <p className={styles.error}>{error}</p>;
  }

  if (!leave) {
    return <p>Leave request not found.</p>;
  }

  const pending = leave.status === "PENDING";

  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Leave Request Details</h1>

        <Link href="/leaves">
          Back to Leave Requests
        </Link>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.card}>
        <div className={styles.row}>
          <span>Employee</span>
          <strong>{leave.employeeName}</strong>
        </div>

        <div className={styles.row}>
          <span>Employee Code</span>
          <strong>{leave.employeeCode}</strong>
        </div>

        <div className={styles.row}>
          <span>Leave Type</span>
          <strong>{leave.leaveTypeName}</strong>
        </div>

        <div className={styles.row}>
          <span>Start Date</span>
          <strong>{leave.startDate}</strong>
        </div>

        <div className={styles.row}>
          <span>End Date</span>
          <strong>{leave.endDate}</strong>
        </div>

        <div className={styles.row}>
          <span>Total Days</span>
          <strong>{leave.totalDays}</strong>
        </div>

        <div className={styles.row}>
          <span>Reason</span>
          <strong>{leave.reason}</strong>
        </div>

        <div className={styles.row}>
          <span>Status</span>
          <strong className={styles.status}>
            {leave.status}
          </strong>
        </div>

        {leave.approvedBy && (
          <div className={styles.row}>
            <span>Approved By</span>
            <strong>{leave.approvedBy}</strong>
          </div>
        )}

        {leave.approvedAt && (
          <div className={styles.row}>
            <span>Decision Date</span>
            <strong>{leave.approvedAt}</strong>
          </div>
        )}

        {leave.rejectionReason && (
          <div className={styles.row}>
            <span>Rejection Reason</span>
            <strong>{leave.rejectionReason}</strong>
          </div>
        )}
      </div>

      {pending && (
        <div className={styles.actions}>
          <h2>Request Decision</h2>

          <textarea
            placeholder="Enter rejection reason if rejecting..."
            value={rejectionReason}
            onChange={(event) =>
              setRejectionReason(event.target.value)
            }
            maxLength={1000}
          />

          <div className={styles.buttons}>
            <button
              disabled={processing}
              onClick={() => handleDecision(true)}
            >
              Approve
            </button>

            <button
              disabled={processing}
              onClick={() => handleDecision(false)}
            >
              Reject
            </button>

            <button
              disabled={processing}
              onClick={handleCancel}
            >
              Cancel Request
            </button>
          </div>
        </div>
      )}

      <button
        className={styles.backButton}
        onClick={() => router.push("/leaves")}
      >
        Back
      </button>
    </div>
  );
}