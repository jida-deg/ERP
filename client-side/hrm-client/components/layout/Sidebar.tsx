"use client";

import Link from "next/link";
import { useAuth } from "@/auth/KeycloakProvider";
import styles from "./Sidebar.module.css";

const hrRoles = ["SYSTEM_ADMIN", "HR_MANAGER", "HR_ADMIN", "HR_STAFF"];

const navigation = [
  { name: "Dashboard", href: "/dashboard", roles: [...hrRoles, "EMPLOYEE"] },
  { name: "Employees", href: "/employees", roles: hrRoles },
  { name: "My Profile", href: "/employees/me", roles: ["EMPLOYEE"] },
  { name: "Departments", href: "/departments", roles: hrRoles },
  {
    name: "Leave Approvals",
    href: "/leaves/approvals",
    roles: ["HR_MANAGER", "HR_ADMIN"],
  },
  { name: "Positions", href: "/positions", roles: hrRoles },
  { name: "Attendance", href: "/attendance", roles: hrRoles },
  { name: "My Attendance", href: "/attendance/me", roles: ["EMPLOYEE"] },
  { name: "Leave", href: "/leaves", roles: hrRoles },
  { name: "My Leave", href: "/leaves/me", roles: ["EMPLOYEE"] },
  { name: "Employment", href: "/employment", roles: hrRoles },
  { name: "Payroll", href: "/payroll", roles: hrRoles },

  {
    name: "Recruitment",
    href: "/recruitment",
    roles: hrRoles,
    children: [
      { name: "Job Vacancies", href: "/recruitment/vacancies" },
      { name: "Candidates", href: "/recruitment/candidates" },
      { name: "Applications", href: "/recruitment/applications" },
      { name: "Interviews", href: "/recruitment/interviews" },
    ],
  },
];

export default function Sidebar() {
  const { roles } = useAuth();
  const visibleNavigation = navigation.filter((item) =>
    item.roles.some((role) => roles.includes(role))
  );

  return (
    <aside className={styles.sidebar}>
      <h2>ERP | HRM</h2>

      <nav className={styles.nav}>
        {visibleNavigation.map((item) => (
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