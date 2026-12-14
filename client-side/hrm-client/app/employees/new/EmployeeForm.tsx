"use client";

import axios from "axios";
import {
  useEffect,
  useState,
  type ChangeEvent,
  type FormEvent,
} from "react";
import {
  getActiveDepartments,
  getActivePositions,
  type DepartmentOption,
  type PositionOption,
} from "@/api-gateway/organization.api";
import { createEmployee } from "@/api-gateway/employee.api";
import employeeSchema, {
  type EmploymentType,
} from "./employee.schema";
import styles from "./EmployeeForm.module.css";

interface ApiError {
  message?: string;
  validationErrors?: Record<string, string>;
}

export default function EmployeeForm() {
  const [formData, setFormData] = useState({
    employeeCode: "",
    firstName: "",
    lastName: "",
    birthDate: "",
    email: "",
    phoneNumber: "",
    hireDate: "",
    employmentType: "" as EmploymentType | "",
    departmentId: "",
    positionId: "",
  });
  const [departments, setDepartments] = useState<DepartmentOption[]>([]);
  const [positions, setPositions] = useState<PositionOption[]>([]);
  const [optionsError, setOptionsError] = useState<string | null>(null);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    let active = true;

    Promise.all([getActiveDepartments(), getActivePositions()])
      .then(([activeDepartments, activePositions]) => {
        if (active) {
          setDepartments(activeDepartments);
          setPositions(activePositions);
        }
      })
      // we editbale
      .catch(() => {
        if (active) {
          setOptionsError(
            "Departments and positions could not be loaded.???? You can still register without an assignment?????."
          );
        }
      });

    return () => {
      active = false;
    };
  }, []);

  function handleChange(
    event: ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) {
    const { name, value } = event.target;
    setFormData((previous) => ({
      ...previous,
      [name]: value,
      ...(name === "departmentId" ? { positionId: "" } : {}),
    }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSubmitError(null);

    const parsedRequest = employeeSchema.safeParse({
      ...formData,
      birthDate: formData.birthDate || undefined,
      phoneNumber: formData.phoneNumber || undefined,
      departmentId: formData.departmentId || undefined,
      positionId: formData.positionId || undefined,
    });

    if (!parsedRequest.success) {
      setSubmitError(parsedRequest.error.issues[0]?.message ?? "Check the form values.");
      return;
    }

    setSubmitting(true);

    try {
      await createEmployee(parsedRequest.data);
      window.alert("Employee registered successfully.");
    } catch (error) {
      if (axios.isAxiosError<ApiError>(error)) {
        const validationMessage = Object.values(
          error.response?.data?.validationErrors ?? {}
        )[0];
        setSubmitError(
          validationMessage ??
            error.response?.data?.message ??
            error.message
        );
      } else {
        setSubmitError(
          error instanceof Error
            ? error.message
            : "Employee registration failed."
        );
      }
    } finally {
      setSubmitting(false);
    }
  }

  const availablePositions = formData.departmentId
    ? positions.filter(
        (position) => position.departmentId === formData.departmentId
      )
    : positions;

  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Register New Employee</h1>

      <form className={styles.form} onSubmit={handleSubmit}>
        <div className={styles.field}>
          <label htmlFor="employeeCode">Employee Code</label>
          <input
            id="employeeCode"
            name="employeeCode"
            type="text"
            maxLength={30}
            value={formData.employeeCode}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="firstName">First Name</label>
          <input
            id="firstName"
            name="firstName"
            type="text"
            maxLength={100}
            value={formData.firstName}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="lastName">Last Name</label>
          <input
            id="lastName"
            name="lastName"
            type="text"
            maxLength={100}
            value={formData.lastName}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="birthDate">Birth Date</label>
          <input
            id="birthDate"
            name="birthDate"
            type="date"
            value={formData.birthDate}
            onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="email">Email</label>
          <input
            id="email"
            name="email"
            type="email"
            maxLength={150}
            value={formData.email}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="phoneNumber">Phone Number</label>
          <input
            id="phoneNumber"
            name="phoneNumber"
            type="tel"
            maxLength={20}
            value={formData.phoneNumber}
            onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="hireDate">Hire Date</label>
          <input
            id="hireDate"
            name="hireDate"
            type="date"
            value={formData.hireDate}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="employmentType">Employment Type</label>
          <select
            id="employmentType"
            name="employmentType"
            value={formData.employmentType}
            onChange={handleChange}
            required
          >
            <option value="">Select an employment type</option>
            <option value="PERMANENT">Permanent</option>
            <option value="CONTRACT">Contract</option>
            <option value="TEMPORARY">Temporary</option>
            <option value="INTERN">Intern</option>
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="departmentId">Department (optional)</label>
          <select
            id="departmentId"
            name="departmentId"
            value={formData.departmentId}
            onChange={handleChange}
          >
            <option value="">No department</option>
            {departments.map((department) => (
              <option key={department.id} value={department.id}>
                {department.name}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="positionId">Position (optional)</label>
          <select
            id="positionId"
            name="positionId"
            value={formData.positionId}
            onChange={handleChange}
          >
            <option value="">No position</option>
            {availablePositions.map((position) => (
              <option key={position.id} value={position.id}>
                {position.title}
              </option>
            ))}
          </select>
        </div>

        {optionsError && (
          <p className={styles.error} role="alert">
            {optionsError}
          </p>
        )}

        {submitError && (
          <p className={styles.error} role="alert">
            {submitError}
          </p>
        )}

        <button
          type="submit"
          className={styles.submitButton}
          disabled={submitting}
        >
          {submitting ? "Registering..." : "Register Employee"}
        </button>
      </form>
    </div>
  );
}
