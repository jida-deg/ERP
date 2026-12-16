"use client";

import { useEffect, useState } from "react";
import apiClient from "@/api-gateway/axios";
import type { EmployeeResponse } from "@/api-gateway/employee.api";

export default function MyProfilePage() {
  const [employee, setEmployee] = useState<EmployeeResponse | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    apiClient
      .get<EmployeeResponse>("/employees/me")
      .then(({ data }) => {
        if (active) setEmployee(data);
      })
      .catch((loadError: unknown) => {
        console.error("Failed to load employee profile:", loadError);
        if (active) setError("Unable to load your employee profile.");
      });

    return () => {
      active = false;
    };
  }, []);

  return (
    <main style={{ padding: 32, maxWidth: 760 }}>
      <h1>My Profile</h1>
      {error && <p role="alert">{error}</p>}
      {!employee && !error && <p>Loading your profile...</p>}
      {employee && (
        <dl style={{ display: "grid", gridTemplateColumns: "160px 1fr", gap: 12 }}>
          <dt>Employee code</dt><dd>{employee.employeeCode}</dd>
          <dt>Name</dt><dd>{employee.firstName} {employee.lastName}</dd>
          <dt>Email</dt><dd>{employee.email}</dd>
          <dt>Phone</dt><dd>{employee.phoneNumber || "Not provided"}</dd>
          <dt>Hire date</dt><dd>{employee.hireDate}</dd>
          <dt>Employment status</dt><dd>{employee.employmentStatus}</dd>
          <dt>Employment type</dt><dd>{employee.employmentType}</dd>
        </dl>
      )}
    </main>
  );
}
