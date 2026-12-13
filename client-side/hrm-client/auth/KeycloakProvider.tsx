"use client";

import { useEffect, useState } from "react";
import keycloak from "./keycloak";

export default function KeycloakProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [authenticated, setAuthenticated] = useState(false);

  useEffect(() => {
    keycloak
      .init({
        onLoad: "login-required",
        pkceMethod: "S256",
      })
      .then((authenticated) => {
        setAuthenticated(authenticated);
      })
      .catch((error) => {
        console.error("Keycloak initialization failed:", error);
      });
  }, []);

  if (!authenticated) {
    return <p>Loading authentication...</p>;
  }

  return <>{children}</>;
}