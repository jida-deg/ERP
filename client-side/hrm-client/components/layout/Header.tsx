"use client";

import { useAuth } from "@/auth/KeycloakProvider";
import styles from "./Header.module.css";

export default function Header() {
  const { logout, roles } = useAuth();

  return (
    <header className={styles.header}>
      <h2 className={styles.title}>
        Human Resource Management
      </h2>

      <div className={styles.actions}>
        <button type="button" className={styles.notification}>
          Notifications
        </button>

        <div className={styles.profile}>
          {roles.join(", ") || "User"}
        </div>

        <button
          type="button"
          className={styles.logout}
          onClick={logout}
        >
          Logout
        </button>
      </div>
    </header>
  );
}