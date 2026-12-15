import Link from "next/link";
import styles from "./Sidebar.module.css";

const navigation = [
  { name: "Dashboard", href: "/dashboard" },
  { name: "Employees", href: "/employees" },
  { name: "Departments", href: "/departments" },
  { name: "Positions", href: "/positions" },
  { name: "Attendance", href: "/attendance" },
  { name: "Leave", href: "/leaves" },
  { name: "Employment", href: "/employment" },
  { name: "Payroll", href: "/payroll" },
  { name: "Recruitment", href: "/recruitment" },
];

export default function Sidebar() {
  return (
    <aside className={styles.sidebar}>
      <h2>ERP | HRM</h2>

      <nav className={styles.nav}>
        {navigation.map((item) => (
          <Link
            key={item.name}
            href={item.href}
            className={styles.link}
          >
            {item.name}
          </Link>
        ))}
      </nav>
    </aside>
  );
}