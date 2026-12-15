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

  {
    name: "Recruitment",
    href: "/recruitment",
    children: [
      { name: "Job Vacancies", href: "/recruitment/vacancies" },
      { name: "Candidates", href: "/recruitment/candidates" },
      { name: "Applications", href: "/recruitment/applications" },
      { name: "Interviews", href: "/recruitment/interviews" },
    ],
  },
];

export default function Sidebar() {
  return (
    <aside className={styles.sidebar}>
      <h2>ERP | HRM</h2>

      <nav className={styles.nav}>
        {navigation.map((item) => (
          <div key={item.name}>
            <Link href={item.href} className={styles.link}>
              {item.name}
            </Link>

            {item.children && (
              <div className={styles.subNav}>
                {item.children.map((child) => (
                  <Link
                    key={child.name}
                    href={child.href}
                    className={styles.subLink}
                  >
                    {child.name}
                  </Link>
                ))}
              </div>
            )}
          </div>
        ))}
      </nav>
    </aside>
  );
}