"use client";

import { useCallback, useEffect, useState, type FormEvent } from "react";
import apiClient from "@/api-gateway/axios";
import type {
  LeaveBalanceResponse,
  LeaveRequestResponse,
  LeaveTypeResponse,
} from "@/api-gateway/leave.types";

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
    <main style={{ padding: 32 }}>
      <h1>My Leave</h1>
      {error && <p role="alert">{error}</p>}
      {loading ? <p>Loading leave information...</p> : (
        <>
          <h2>Balances</h2>
          <ul>
            {balances.map((balance) => (
              <li key={balance.id}>
                {balance.leaveTypeName}: {balance.remainingDays} days remaining
              </li>
            ))}
            {balances.length === 0 && <li>No leave balances found.</li>}
          </ul>

          <h2>Request leave</h2>
          <form onSubmit={submitRequest} style={{ display: "grid", gap: 12, maxWidth: 400 }}>
            <label>
              Leave type
              <select
                required
                value={leaveTypeId}
                onChange={(event) => setLeaveTypeId(event.target.value)}
              >
                {types.map((type) => <option key={type.id} value={type.id}>{type.name}</option>)}
              </select>
            </label>
            <label>Start date <input required type="date" value={startDate} onChange={(event) => setStartDate(event.target.value)} /></label>
            <label>End date <input required type="date" value={endDate} onChange={(event) => setEndDate(event.target.value)} /></label>
            <label>Reason <textarea required maxLength={1000} value={reason} onChange={(event) => setReason(event.target.value)} /></label>
            <button disabled={saving || types.length === 0}>Submit request</button>
          </form>

          <h2>My requests</h2>
          <ul>
            {requests.map((request) => (
              <li key={request.id}>
                {request.leaveTypeName}: {request.startDate} – {request.endDate} ({request.status})
                {request.status === "PENDING" && (
                  <button type="button" onClick={() => void cancelRequest(request.id)}>Cancel</button>
                )}
              </li>
            ))}
            {requests.length === 0 && <li>No leave requests yet.</li>}
          </ul>
        </>
      )}
    </main>
  );
}
