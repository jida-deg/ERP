"use client";

import Link from "next/link";
import {
  BriefcaseBusiness,
  Users,
  FileText,
  CalendarDays,
} from "lucide-react";

import styles from "./Recruitment.module.css";

const recruitmentModules = [
  {
    title: "Job Vacancies",
    description: "Create and manage available job positions.",
    href: "/recruitment/vacancies",
    icon: BriefcaseBusiness,
  },
  {
    title: "Candidates",
    description: "Manage candidate information and profiles.",
    href: "/recruitment/candidates",
    icon: Users,
  },
  {
    title: "Applications",
    description: "Track applications submitted for vacancies.",
    href: "/recruitment/applications",
    icon: FileText,
  },
  {
    title: "Interviews",
    description: "Schedule and manage candidate interviews.",
    href: "/recruitment/interviews",
    icon: CalendarDays,
  },
];

export default function RecruitmentPage() {
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Recruitment</h1>
        <p>Manage the organization's hiring process.</p>
      </div>

      <div className={styles.grid}>
        {recruitmentModules.map((module) => {
          const Icon = module.icon;

          return (
            <Link
              href={module.href}
              key={module.title}
              className={styles.card}
            >
              <Icon size={28} />

              <h2>{module.title}</h2>

              <p>{module.description}</p>

              <span>Open module →</span>
            </Link>
          );
        })}
      </div>
    </div>
  );
}