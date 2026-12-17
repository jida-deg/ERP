"use client";

import { useEffect, useState } from "react";
import axios from "axios";
import apiClient from "@/api-gateway/axios";
import type { EmployeeResponse } from "@/api-gateway/employee.api";
import styles from "./MyProfile.module.css";

export default function MyProfilePage() {
  const [employee, setEmployee] = useState<EmployeeResponse | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    const controller = new AbortController();

    apiClient
      .get<EmployeeResponse>("/employees/me", {
        signal: controller.signal,
      })
      .then(({ data }) => {
        if (active) setEmployee(data);
      })
      .catch((loadError: unknown) => {
        if (axios.isCancel(loadError)) return;
        console.error("Failed to load employee profile:", loadError);
        if (!active) return;

        if (axios.isAxiosError(loadError) && loadError.response?.status === 404) {
          setError(
            "No employee profile is linked to this account. Ask an HR administrator to link or create your employee record."
          );
        } else {
          setError("Unable to load your employee profile.");
        }
      });

    return () => {
      active = false;
      controller.abort();
    };
  }, []);

  return (
    <main className={styles.page}>
      <header className={styles.pageHeader}>
        <p className={styles.eyebrow}>Account</p>
        <h1>My Profile</h1>
        <p>View your personal and employment information.</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {!employee && !error && (
        <div className={styles.stateCard} role="status">
          <span className={styles.spinner} aria-hidden="true" />
          <p>Loading your profile...</p>
        </div>
      )}
      {employee && (
        <section className={styles.profileCard} aria-label="Employee profile">
          <div className={styles.identity}>
            <div className={styles.avatar} aria-hidden="true">
              {employee.firstName.charAt(0)}{employee.lastName.charAt(0)}
            </div>
            <div>
              <h2>{employee.firstName} {employee.lastName}</h2>
              <p>{employee.email}</p>
            </div>
            <span className={styles.status}>{employee.employmentStatus}</span>
          </div>

          <dl className={styles.details}>
            <div className={styles.detail}>
              <dt>Employee code</dt>
              <dd>{employee.employeeCode}</dd>
            </div>
            <div className={styles.detail}>
              <dt>Phone</dt>
              <dd>{employee.phoneNumber || "Not provided"}</dd>
            </div>
            <div className={styles.detail}>
              <dt>Hire date</dt>
              <dd>{employee.hireDate}</dd>
            </div>
            <div className={styles.detail}>
              <dt>Employment type</dt>
              <dd>{employee.employmentType}</dd>
            </div>
          </dl>
        </section>
      )}
    </main>
  );
}
