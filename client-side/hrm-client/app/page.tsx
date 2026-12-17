import Link from "next/link";
import styles from "./Home.module.css";

export default function Home() {
  return (
    <main className={styles.page}>
      <section className={styles.hero}>
        <div className={styles.content}>
          <p className={styles.eyebrow}>People operations, made simpler</p>
          <h1>Welcome to your HR workspace</h1>
          <p className={styles.description}>
            Manage employee information, attendance, leave, payroll, and
            recruitment from one organized workspace.
          </p>
          <Link className={styles.primaryButton} href="/dashboard">
            Open dashboard
            <span aria-hidden="true">→</span>
          </Link>
        </div>
        <div className={styles.illustration} aria-hidden="true">
          <div className={styles.orbit}>
            <span className={styles.orbitDot} />
            <div className={styles.peopleIcon}>
              <span />
              <span />
              <span />
            </div>
          </div>
          <div className={styles.statCard}>
            <span className={styles.statIcon}>+</span>
            <div>
              <strong>People first</strong>
              <span>Your HR, in one place</span>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
