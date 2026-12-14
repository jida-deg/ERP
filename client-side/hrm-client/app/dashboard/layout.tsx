import Header from "@/components/layout/Header";
import Sidebar from "@/components/layout/Sidebar";
import styles from "./Dashboard.module.css";

export const instant = false;

interface DashboardLayoutProps {
  children: React.ReactNode;
}

export default function DashboardLayout(
  { children }: DashboardLayoutProps
) {
  return (
    <div className={styles.dashboardLayout}>
      <Sidebar />
      <div className={styles.dashboardContent}>
        <Header />
        <main className={styles.dashboardMain}>{children}</main>
      </div>
    </div>
  );
}