import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: "http://localhost:8083",
  realm: "erp",
  clientId: "hrm-frontend",
});

if (typeof window !== "undefined") {
  (window as any).keycloak = keycloak;
}

export default keycloak;