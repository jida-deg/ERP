import styles from "./Header.module.css";

export default function Header() {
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
          Administrator
        </div>
      </div>
    </header>
  );
}