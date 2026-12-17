"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";

import {
  decideLeaveRequest,
  getLeaveRequests,
} from "@/api-gateway/leave.api";
import type { LeaveRequestResponse } from "@/api-gateway/leave.types";
import { useAuth } from "@/auth/KeycloakProvider";

import styles from "./Approvals.module.css";

interface LeaveRequestPage {
  content: LeaveRequestResponse[];
  totalElements: number;
  totalPages: number;
}

const pageSize = 10;
const approverRoles = ["HR_MANAGER", "HR_ADMIN"];

export default function LeaveApprovalsPage() {
  const { roles } = useAuth();
  const canApprove = roles.some((role) => approverRoles.includes(role));

  const [requests, setRequests] = useState<LeaveRequestResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [processingId, setProcessingId] = useState<string | null>(null);
  const [rejectingId, setRejectingId] = useState<string | null>(null);
  const [rejectionReason, setRejectionReason] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const loadRequests = useCallback(async () => {
    if (!canApprove) return;

    try {
      setLoading(true);
      setError("");

      const data: LeaveRequestPage = await getLeaveRequests(page, pageSize, {
        status: "PENDING",
      });

      setRequests(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch (loadError: unknown) {
      console.error("Failed to load pending leave requests:", loadError);
      setError("Unable to load pending leave requests. Please try again.");
    } finally {
      setLoading(false);
    }
  }, [canApprove, page]);

  useEffect(() => {
    void Promise.resolve().then(loadRequests);
  }, [loadRequests]);

  async function submitDecision(
    request: LeaveRequestResponse,
    approved: boolean
  ) {
    const reason = rejectionReason.trim();
    if (!approved && !reason) {
      setError("Enter a reason before rejecting this request.");
      return;
    }

    try {
      setProcessingId(request.id);
      setError("");
      setMessage("");

      await decideLeaveRequest(request.id, {
        approved,
        rejectionReason: approved ? undefined : reason,
      });

      setRequests((current) =>
        current.filter((item) => item.id !== request.id)
      );
      setTotalElements((current) => Math.max(0, current - 1));
      setMessage(
        `Leave request for ${request.employeeName} ${
          approved ? "approved" : "rejected"
        }.`
      );
      setRejectingId(null);
      setRejectionReason("");

      if (requests.length === 1 && page > 0) {
        setPage((current) => current - 1);
      }
    } catch (decisionError: unknown) {
      console.error("Failed to decide leave request:", decisionError);
      setError(
        `Unable to ${approved ? "approve" : "reject"} this request. Check the request status and your permissions.`
      );
    } finally {
      setProcessingId(null);
    }
  }

  if (!canApprove) {
    return (
      <main className={styles.page}>
        <section className={styles.accessCard}>
          <span className={styles.accessIcon} aria-hidden="true">
            !
          </span>
          <h1>Approval access required</h1>
          <p>
            Only HR managers and HR administrators can review and decide leave
            requests.
          </p>
          <Link href="/leaves" className={styles.secondaryButton}>
            Back to leave management
          </Link>
        </section>
      </main>
    );
  }

  return (
    <main className={styles.page}>
      <header className={styles.header}>
        <div>
          <p className={styles.eyebrow}>Leave management</p>
          <h1>Leave approvals</h1>
          <p className={styles.description}>
            Review pending employee requests and record your decision.
          </p>
        </div>
        <Link href="/leaves" className={styles.secondaryButton}>
          All leave requests
        </Link>
      </header>

      <section className={styles.summary} aria-label="Pending requests summary">
        <span className={styles.summaryIcon} aria-hidden="true">
          ⏳
        </span>
        <div>
          <strong>{totalElements}</strong>
          <span>pending {totalElements === 1 ? "request" : "requests"}</span>
        </div>
      </section>

      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}
      {message && (
        <p className={styles.success} role="status">
          {message}
        </p>
      )}

      {loading ? (
        <div className={styles.stateCard} role="status">
          Loading pending requests...
        </div>
      ) : requests.length === 0 ? (
        <section className={styles.emptyState}>
          <span className={styles.emptyIcon} aria-hidden="true">
            ✓
          </span>
          <h2>You&apos;re all caught up</h2>
          <p>There are no pending leave requests to review.</p>
        </section>
      ) : (
        <section
          className={styles.requestList}
          aria-label="Pending leave requests"
        >
          {requests.map((request) => {
            const processing = processingId === request.id;
            const rejecting = rejectingId === request.id;

            return (
              <article className={styles.requestCard} key={request.id}>
                <div className={styles.requestHeader}>
                  <div>
                    <p className={styles.employeeName}>
                      {request.employeeName}
                    </p>
                    <p className={styles.employeeCode}>
                      Employee {request.employeeCode}
                    </p>
                  </div>
                  <span className={styles.pendingBadge}>Pending</span>
                </div>

                <div className={styles.requestDetails}>
                  <div className={styles.detail}>
                    <span>Leave type</span>
                    <strong>{request.leaveTypeName}</strong>
                  </div>
                  <div className={styles.detail}>
                    <span>Dates</span>
                    <strong>
                      {request.startDate} – {request.endDate}
                    </strong>
                  </div>
                  <div className={styles.detail}>
                    <span>Duration</span>
                    <strong>
                      {request.totalDays}{" "}
                      {request.totalDays === 1 ? "day" : "days"}
                    </strong>
                  </div>
                </div>

                <div className={styles.reason}>
                  <span>Reason for leave</span>
                  <p>{request.reason}</p>
                </div>

                {rejecting && (
                  <div className={styles.rejectionForm}>
                    <label htmlFor={`rejection-reason-${request.id}`}>
                      Reason for rejection
                    </label>
                    <textarea
                      id={`rejection-reason-${request.id}`}
                      value={rejectionReason}
                      maxLength={1000}
                      onChange={(event) =>
                        setRejectionReason(event.target.value)
                      }
                      placeholder="Explain why this request is being rejected"
                      disabled={processing}
                    />
                    <span className={styles.characterCount}>
                      {rejectionReason.length}/1000
                    </span>
                  </div>
                )}

                <footer className={styles.cardFooter}>
                  <Link
                    href={`/leaves/${request.id}`}
                    className={styles.detailsLink}
                  >
                    View request
                  </Link>
                  <div className={styles.actions}>
                    {rejecting ? (
                      <>
                        <button
                          type="button"
                          className={styles.cancelButton}
                          onClick={() => {
                            setRejectingId(null);
                            setRejectionReason("");
                            setError("");
                          }}
                          disabled={processing}
                        >
                          Keep pending
                        </button>
                        <button
                          type="button"
                          className={styles.rejectButton}
                          onClick={() => void submitDecision(request, false)}
                          disabled={processing}
                        >
                          {processing ? "Rejecting..." : "Confirm rejection"}
                        </button>
                      </>
                    ) : (
                      <>
                        <button
                          type="button"
                          className={styles.rejectButton}
                          onClick={() => {
                            setRejectingId(request.id);
                            setRejectionReason("");
                            setError("");
                          }}
                          disabled={processingId !== null}
                        >
                          Reject
                        </button>
                        <button
                          type="button"
                          className={styles.approveButton}
                          onClick={() => void submitDecision(request, true)}
                          disabled={processing}
                        >
                          {processing ? "Approving..." : "Approve"}
                        </button>
                      </>
                    )}
                  </div>
                </footer>
              </article>
            );
          })}
        </section>
      )}

      {!loading && totalPages > 1 && (
        <nav className={styles.pagination} aria-label="Leave request pages">
          <button
            type="button"
            className={styles.secondaryButton}
            disabled={page === 0}
            onClick={() => setPage((current) => current - 1)}
          >
            Previous
          </button>
          <span>
            Page {page + 1} of {totalPages}
          </span>
          <button
            type="button"
            className={styles.secondaryButton}
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((current) => current + 1)}
          >
            Next
          </button>
        </nav>
      )}
    </main>
  );
}