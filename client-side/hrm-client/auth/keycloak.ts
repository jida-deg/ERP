import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: "http://localhost:8083",
  realm: "erp",
  clientId: "hrm-frontend",
});

export default keycloak;