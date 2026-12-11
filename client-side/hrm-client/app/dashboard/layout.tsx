import type { ReactNode } from "react";

interface DashboardLayoutProps {
  children: ReactNode;
}

export default function DashboardLayout({
  children,
}: DashboardLayoutProps) {
  return (
    <div className="dashboard-layout">
      <aside className="sidebar">
        <h2>ERP | HRM</h2>

        <nav>
          <ul>
            <li>Dashboard</li>
            <li>Employees</li>
            <li>Departments</li>
            <li>Positions</li>
            <li>Attendance</li>
            <li>Leave</li>
            <li>Employment</li>
            <li>Payroll</li>
            <li>Recruitment</li>
          </ul>
        </nav>
      </aside>

      <div className="dashboard-main">
        <header className="dashboard-header">
          <h2>Human Resource Management</h2>
        </header>

        <main className="dashboard-content">
          {children}
        </main>
      </div>
    </div>
  );
}