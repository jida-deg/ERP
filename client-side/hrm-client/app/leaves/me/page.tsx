"use client";

import { useCallback, useEffect, useState, type FormEvent } from "react";
import apiClient from "@/api-gateway/axios";
import type {
  LeaveBalanceResponse,
  LeaveRequestResponse,
  LeaveTypeResponse,
} from "@/api-gateway/leave.types";
import styles from "./MyLeave.module.css";

export default function MyLeavePage() {
  const [requests, setRequests] = useState<LeaveRequestResponse[]>([]);
  const [balances, setBalances] = useState<LeaveBalanceResponse[]>([]);
  const [types, setTypes] = useState<LeaveTypeResponse[]>([]);
  const [leaveTypeId, setLeaveTypeId] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const loadLeaveData = useCallback(async () => {
    try {
      setError("");
      const [requestResponse, balanceResponse, typeResponse] = await Promise.all([
        apiClient.get<LeaveRequestResponse[]>("/leaves/me/requests"),
        apiClient.get<LeaveBalanceResponse[]>("/leaves/me/balances"),
        apiClient.get<LeaveTypeResponse[]>("/leaves/me/types"),
      ]);
      setRequests(requestResponse.data);
      setBalances(balanceResponse.data);
      setTypes(typeResponse.data);
      setLeaveTypeId((current) => current || typeResponse.data[0]?.id || "");
    } catch (loadError: unknown) {
      console.error("Failed to load personal leave information:", loadError);
      setError("Unable to load your leave information.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void Promise.resolve().then(loadLeaveData);
  }, [loadLeaveData]);

  async function submitRequest(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    try {
      setSaving(true);
      setError("");
      await apiClient.post("/leaves/me/requests", {
        leaveTypeId,
        startDate,
        endDate,
        reason,
      });
      setStartDate("");
      setEndDate("");
      setReason("");
      await loadLeaveData();
    } catch (saveError: unknown) {
      console.error("Failed to create leave request:", saveError);
      setError("Unable to submit your leave request.");
    } finally {
      setSaving(false);
    }
  }

  async function cancelRequest(requestId: string) {
    try {
      setError("");
      await apiClient.patch(`/leaves/me/requests/${requestId}/cancel`);
      await loadLeaveData();
    } catch (cancelError: unknown) {
      console.error("Failed to cancel leave request:", cancelError);
      setError("Unable to cancel this leave request.");
    }
  }

  return (
    <main className={styles.page}>
      <header className={styles.pageHeader}>
        <p className={styles.eyebrow}>Self service</p>
        <h1>My Leave</h1>
        <p>Check your available leave and manage your requests.</p>
      </header>
      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}
      {loading ? (
        <div className={styles.stateCard} role="status">
          Loading leave information...
        </div>
      ) : (
        <>
          <section className={styles.section}>
            <div className={styles.sectionHeader}>
              <div>
                <h2>Leave balances</h2>
                <p>Available days by leave type</p>
              </div>
            </div>
            <div className={styles.balanceGrid}>
              {balances.map((balance) => (
                <article className={styles.balanceCard} key={balance.id}>
                  <p>{balance.leaveTypeName}</p>
                  <strong>{balance.remainingDays}</strong>
                  <span>days remaining</span>
                </article>
              ))}
              {balances.length === 0 && (
                <p className={styles.emptyState}>No leave balances found.</p>
              )}
            </div>
          </section>

          <section className={styles.section}>
            <div className={styles.sectionHeader}>
              <div>
                <h2>Request leave</h2>
                <p>Submit a new leave request for approval.</p>
              </div>
            </div>
            <form className={styles.form} onSubmit={submitRequest}>
              <label>
                Leave type
                <select
                  required
                  value={leaveTypeId}
                  onChange={(event) => setLeaveTypeId(event.target.value)}
                >
                  {types.map((type) => (
                    <option key={type.id} value={type.id}>
                      {type.name}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Start date
                <input
                  required
                  type="date"
                  value={startDate}
                  onChange={(event) => setStartDate(event.target.value)}
                />
              </label>
              <label>
                End date
                <input
                  required
                  type="date"
                  value={endDate}
                  onChange={(event) => setEndDate(event.target.value)}
                />
              </label>
              <label>
                Reason
                <textarea
                  required
                  maxLength={1000}
                  value={reason}
                  onChange={(event) => setReason(event.target.value)}
                />
              </label>
              <button
                className={styles.primaryButton}
                disabled={saving || types.length === 0}
              >
                {saving ? "Submitting..." : "Submit request"}
              </button>
            </form>
          </section>

          <section className={styles.section}>
            <div className={styles.sectionHeader}>
              <div>
                <h2>My requests</h2>
                <p>Track the status of your submitted leave requests.</p>
              </div>
              <span className={styles.requestCount}>{requests.length} requests</span>
            </div>
            <ul className={styles.requestList}>
              {requests.map((request) => (
                <li className={styles.requestItem} key={request.id}>
                  <div className={styles.requestInfo}>
                    <strong>{request.leaveTypeName}</strong>
                    <span>{request.startDate} – {request.endDate}</span>
                  </div>
                  <div className={styles.requestActions}>
                    <span className={styles.status}>{request.status}</span>
                    {request.status === "PENDING" && (
                      <button
                        className={styles.cancelButton}
                        type="button"
                        onClick={() => void cancelRequest(request.id)}
                      >
                        Cancel
                      </button>
                    )}
                  </div>
                </li>
              ))}
              {requests.length === 0 && (
                <li className={styles.emptyState}>No leave requests yet.</li>
              )}
            </ul>
          </section>
        </>
      )}
    </main>
  );
}
