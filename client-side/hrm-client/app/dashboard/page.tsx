import styles from "./Dashboard.module.css";

export const instant = false;

const statistics = [
  { title: "Total Employees", value: "" },
  { title: "Departments", value: "" },
  { title: "On Leave", value: "" },
  { title: "Open Vacancies", value: "" },
];

export default function DashboardPage() {
  return (
    <div className={styles.container}>
      <div>
        <h1 className={styles.title}>HRM Dashboard</h1>
        <p className={styles.description}>
          Welcome to the Human Resource Management System.
        </p>
      </div>

      <div className={styles.cards}>
        {statistics.map((item) => (
          <div className={styles.card} key={item.title}>
            <p className={styles.cardTitle}>{item.title}</p>
            <h2 className={styles.cardValue}>{item.value}</h2>
          </div>
        ))}
      </div>
    </div>
  );
}