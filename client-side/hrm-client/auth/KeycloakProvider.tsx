"use client";

import {
  createContext,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react";

import keycloak from "./keycloak";

interface AuthContextType {
  authenticated: boolean;
  roles: string[];
  logout: () => void;
}

const applicationRoles = [
  "SYSTEM_ADMIN",
  "HR_MANAGER",
  "HR_ADMIN",
  "HR_STAFF",
  "EMPLOYEE",
] as const;

const AuthContext = createContext<AuthContextType | undefined>(
  undefined
);

// Prevent multiple initialization attempts during React Strict Mode.
let initPromise: Promise<boolean> | undefined;

function initializeKeycloak() {
  if (!initPromise) {
    initPromise = keycloak.init({
      onLoad: "login-required",
      pkceMethod: "S256",
      checkLoginIframe: false,
    });
  }

  return initPromise;
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside KeycloakProvider");
  }

  return context;
}

export default function KeycloakProvider({
  children,
}: {
  children: ReactNode;
}) {
  const [authenticated, setAuthenticated] = useState(false);
  const [roles, setRoles] = useState<string[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    initializeKeycloak()
      .then((isAuthenticated) => {
        if (active) {
          setAuthenticated(isAuthenticated);
          if (isAuthenticated) {
            setRoles(
              applicationRoles.filter(
                (role) =>
                  keycloak.hasRealmRole(role) ||
                  keycloak.hasRealmRole(`ROLE_${role}`) ||
                  keycloak.hasResourceRole(role, "hrm-service") ||
                  keycloak.hasResourceRole(`ROLE_${role}`, "hrm-service")
              )
            );
            console.log(isAuthenticated)
          }
        }
      })
      .catch((error) => {
        console.error("Keycloak initialization failed:", error);

        if (active) {
          setError("Authentication initialization failed.");
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, []);

  function logout() {
    keycloak.logout({
      redirectUri: window.location.origin,
    });
  }

  if (loading) {
    return <p>Loading authentication...</p>;
  }

  if (error) {
    return <p>{error}</p>;
  }

  if (!authenticated) {
    return <p>Authentication required.</p>;
  }

  return (
    <AuthContext.Provider value={{ authenticated, roles, logout }}>
      {children}
    </AuthContext.Provider>
  );
}