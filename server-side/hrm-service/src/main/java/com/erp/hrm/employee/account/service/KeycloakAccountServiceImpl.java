package com.erp.hrm.employee.account.service;

import com.erp.hrm.employee.account.config.KeycloakProperties;
import com.erp.hrm.employee.entity.Employee;
import com.erp.hrm.employee.entity.EmployeeAccountStatus;
import com.erp.hrm.employee.repository.EmployeeRepository;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class KeycloakAccountServiceImpl implements KeycloakAccountService {

    private final EmployeeRepository employeeRepository;
    private final KeycloakProperties properties;
    private final RestClient restClient;

    public KeycloakAccountServiceImpl(
            EmployeeRepository employeeRepository,
            KeycloakProperties properties
    ) {
        this.employeeRepository = employeeRepository;
        this.properties = properties;
        this.restClient = RestClient.builder().build();
    }

   private String getAdminToken() {

    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

    form.add("grant_type", "client_credentials");
    form.add("client_id", properties.admin().clientId());
    form.add("client_secret", properties.admin().clientSecret());

    Map<String, Object> response = restClient.post()
            .uri(properties.serverUrl()
                    + "/realms/"
                    + properties.realm()
                    + "/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});

    if (response == null || response.get("access_token") == null) {
        throw new IllegalStateException(
                "Could not obtain Keycloak admin access token");
    }

    return response.get("access_token").toString();
}

@Override
public String createEmployeeAccount(UUID employeeId) {

    Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Employee not found"));

    if (employee.getKeycloakUserId() != null) {
        throw new IllegalStateException(
                "Employee already has a Keycloak account");
    }

    String token = getAdminToken();

    Map<String, Object> user = Map.of(
            "username", employee.getEmail(),
            "email", employee.getEmail(),
            "firstName", employee.getFirstName(),
            "lastName", employee.getLastName(),
            "enabled", true,
            "emailVerified", false
    );

    var response = restClient.post()
            .uri("/admin/realms/{realm}/users", properties.realm())
            .headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(user)
            .retrieve()
            .toBodilessEntity();

    var location = response.getHeaders().getLocation();

    if (location == null) {
        throw new IllegalStateException(
                "Keycloak created the user but did not return a user location");
    }

    String keycloakUserId =
            location.getPath().substring(
                    location.getPath().lastIndexOf('/') + 1);

    // Save the identity link immediately.
    employee.setKeycloakUserId(keycloakUserId);
    employee.setAccountStatus(EmployeeAccountStatus.FAILED);
    employeeRepository.save(employee);

    try {

        // Assign the default employee role.
        assignEmployeeRole(keycloakUserId, token);

        // Send password setup invitation.
        sendPasswordSetupInvitation(keycloakUserId);

        // Update account status after successful invitation.
        employee.setAccountStatus(
                EmployeeAccountStatus.INVITATION_PENDING);

        employeeRepository.save(employee);

        return keycloakUserId;

    } catch (Exception exception) {

        employee.setAccountStatus(EmployeeAccountStatus.FAILED);
        employeeRepository.save(employee);

        throw new IllegalStateException(
                "Keycloak account was created, but setup was not completed. "
                        + "Keycloak user ID: " + keycloakUserId,
                exception
        );
    }
}
    private void assignEmployeeRole(String userId, String token) {

    // Find the internal Keycloak client ID for hrm-service
    List<Map<String, Object>> clients = restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/admin/realms/{realm}/clients")
                    .queryParam("clientId",
                            properties.admin().roleClientId())
                    .build(properties.realm()))
            .headers(headers -> headers.setBearerAuth(token))
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});

    if (clients == null || clients.isEmpty()) {
        throw new IllegalStateException(
                "HRM Keycloak client not found");
    }

    String clientUuid = clients.get(0).get("id").toString();

    // Retrieve the EMPLOYEE role
    Map<String, Object> employeeRole = restClient.get()
            .uri("/admin/realms/{realm}/clients/{clientId}/roles/EMPLOYEE",
                    properties.realm(), clientUuid)
            .headers(headers -> headers.setBearerAuth(token))
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});

    if (employeeRole == null) {
        throw new IllegalStateException(
                "EMPLOYEE role not found in hrm-service");
    }

    // Assign the role to the newly created user
    restClient.post()
            .uri("/admin/realms/{realm}/users/{userId}/role-mappings/clients/{clientId}",
                    properties.realm(), userId, clientUuid)
            .headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(List.of(employeeRole))
            .retrieve()
            .toBodilessEntity();
}
   @Override
public void sendPasswordSetupInvitation(String keycloakUserId) {

    String token = getAdminToken();

    restClient.put()
            .uri(uriBuilder -> uriBuilder
                    .path("/admin/realms/{realm}/users/{userId}/execute-actions-email")
                    .queryParam("lifespan", 86400)
                    .build(properties.realm(), keycloakUserId))
            .headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(List.of("UPDATE_PASSWORD"))
            .retrieve()
            .toBodilessEntity();
}

  @Override
public void disableEmployeeAccount(String keycloakUserId) {

    String token = getAdminToken();

    restClient.put()
            .uri("/admin/realms/{realm}/users/{userId}",
                    properties.realm(), keycloakUserId)
            .headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("enabled", false))
            .retrieve()
            .toBodilessEntity();

    employeeRepository.findByKeycloakUserId(keycloakUserId)
            .ifPresent(employee -> {
                employee.setAccountStatus(EmployeeAccountStatus.DISABLED);
                employeeRepository.save(employee);
            });
}
 @Override
public void enableEmployeeAccount(String keycloakUserId) {

    String token = getAdminToken();

    restClient.put()
            .uri("/admin/realms/{realm}/users/{userId}",
                    properties.realm(), keycloakUserId)
            .headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("enabled", true))
            .retrieve()
            .toBodilessEntity();

    employeeRepository.findByKeycloakUserId(keycloakUserId)
            .ifPresent(employee -> {
                employee.setAccountStatus(EmployeeAccountStatus.ACTIVE);
                employeeRepository.save(employee);
            });
}
}