import Link from "next/link";
import styles from "./Employees.module.css";

export default function EmployeesPage() {
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <div>
          <h1>Employees</h1>
          <p>Manage your organization's employees.</p>
        </div>

        <Link href="/employees/new" className={styles.addButton}>
          Add Employee
        </Link>
      </div>

      <div className={styles.content}>
        <p>Employee records will appear here.</p>
      </div>
    </div>
  );
}