import { createElement } from "react";
import { renderToStaticMarkup } from "react-dom/server";
import { beforeEach, describe, expect, it, vi } from "vitest";
import type { ReactNode } from "react";

const { authState } = vi.hoisted(() => ({
  authState: { roles: [] as string[] },
}));

vi.mock("@/auth/KeycloakProvider", () => ({
  useAuth: () => ({ roles: authState.roles, logout: vi.fn() }),
}));

vi.mock("next/link", async () => {
  const { createElement } = await import("react");
  return {
    default: ({
      href,
      children,
    }: {
      href: string;
      children: ReactNode;
    }) => createElement("a", { href }, children),
  };
});

import Sidebar from "./Sidebar";

function renderSidebar() {
  return renderToStaticMarkup(createElement(Sidebar));
}

describe("Sidebar role-based navigation", () => {
  beforeEach(() => {
    authState.roles = [];
  });

  it.each(["SYSTEM_ADMIN", "HR_MANAGER", "HR_ADMIN", "HR_STAFF"])(
    "shows HR navigation for %s",
    (role) => {
      authState.roles = [role];
      const markup = renderSidebar();

      expect(markup).toContain('href="/employees"');
      expect(markup).toContain('href="/departments"');
      expect(markup).toContain('href="/recruitment"');
      expect(markup).not.toContain('href="/employees/me"');
    }
  );

  it("shows personal navigation for employees but hides HR navigation", () => {
    authState.roles = ["EMPLOYEE"];
    const markup = renderSidebar();

    expect(markup).toContain('href="/dashboard"');
    expect(markup).toContain('href="/employees/me"');
    expect(markup).toContain('href="/attendance/me"');
    expect(markup).not.toContain('href="/employees"');
    expect(markup).not.toContain('href="/payroll"');
    expect(markup).not.toContain('href="/leaves/approvals"');
  });

  it.each(["HR_MANAGER", "HR_ADMIN"])(
    "shows leave approvals for %s",
    (role) => {
      authState.roles = [role];

      expect(renderSidebar()).toContain('href="/leaves/approvals"');
    }
  );

  it.each(["SYSTEM_ADMIN", "HR_STAFF", "EMPLOYEE"])(
    "hides leave approvals from %s",
    (role) => {
      authState.roles = [role];

      expect(renderSidebar()).not.toContain('href="/leaves/approvals"');
    }
  );

  it("shows no navigation links for an unrecognized role", () => {
    authState.roles = ["UNKNOWN_ROLE"];

    expect(renderSidebar()).not.toContain("href=");
  });
});
