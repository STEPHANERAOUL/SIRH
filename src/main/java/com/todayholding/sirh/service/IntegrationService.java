package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.IntegrationRequest;
import com.todayholding.sirh.dto.response.IntegrationResponse;
import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IntegrationService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${integration.erp.enabled:false}")
    private boolean erpEnabled;

    @Value("${integration.erp.base-url}")
    private String erpBaseUrl;

    @Value("${integration.erp.api-key}")
    private String erpApiKey;

    @Value("${integration.erp.timeout:5000}")
    private int erpTimeout;

    @Value("${integration.sso.enabled:false}")
    private boolean ssoEnabled;

    @Value("${integration.sso.provider:google}")
    private String ssoProvider;

    @Value("${integration.sso.google.client-id}")
    private String googleClientId;

    @Value("${integration.sso.google.client-secret}")
    private String googleClientSecret;

    @Value("${integration.sso.microsoft.client-id}")
    private String microsoftClientId;

    @Value("${integration.sso.microsoft.client-secret}")
    private String microsoftClientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    public IntegrationResponse syncEmployeeToERP(Long employeeId) {
        if (!erpEnabled) {
            return new IntegrationResponse(false, "ERP integration is not enabled", null, null);
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        try {
            String url = erpBaseUrl + "/api/employees";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + erpApiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("employeeId", employee.getMatricule());
            requestBody.put("firstName", employee.getFirstName());
            requestBody.put("lastName", employee.getLastName());
            requestBody.put("email", employee.getUser() != null ? employee.getUser().getEmail() : "");
            requestBody.put("phone", employee.getContact());
            requestBody.put("position", employee.getPosition());
            requestBody.put("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
            requestBody.put("service", employee.getService());
            requestBody.put("hireDate", employee.getHireDate());
            requestBody.put("status", employee.getStatus());
            requestBody.put("direction", employee.getDirection());

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                return new IntegrationResponse(true, "Employee synced to ERP successfully", response.getBody(), null);
            } else {
                return new IntegrationResponse(false, "Failed to sync employee to ERP", response.getBody(), response.getStatusCode().toString());
            }
        } catch (Exception e) {
            return new IntegrationResponse(false, "Error syncing employee to ERP: " + e.getMessage(), null, e.getClass().getSimpleName());
        }
    }

    public IntegrationResponse syncAllEmployeesToERP() {
        if (!erpEnabled) {
            return new IntegrationResponse(false, "ERP integration is not enabled", null, null);
        }

        List<Employee> employees = employeeRepository.findAll();
        int successCount = 0;
        int failureCount = 0;
        List<Map<String, Object>> errors = new java.util.ArrayList<>();

        for (Employee employee : employees) {
            try {
                IntegrationResponse response = syncEmployeeToERP(employee.getId());
                if (response.isSuccess()) {
                    successCount++;
                } else {
                    failureCount++;
                    Map<String, Object> error = new HashMap<>();
                    error.put("employeeId", employee.getId());
                    error.put("matricule", employee.getMatricule());
                    error.put("error", response.getMessage());
                    errors.add(error);
                }
            } catch (Exception e) {
                failureCount++;
                Map<String, Object> error = new HashMap<>();
                error.put("employeeId", employee.getId());
                error.put("matricule", employee.getMatricule());
                error.put("error", e.getMessage());
                errors.add(error);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("successCount", successCount);
        data.put("failureCount", failureCount);
        data.put("errors", errors);

        return new IntegrationResponse(
                failureCount == 0,
                "Synced " + successCount + " employees to ERP. Failed: " + failureCount,
                data,
                null
        );
    }

    public IntegrationResponse authenticateWithSSO(String token, String provider) {
        if (!ssoEnabled) {
            return new IntegrationResponse(false, "SSO integration is not enabled", null, null);
        }

        try {
            String url;
            HttpHeaders headers = new HttpHeaders();
            Map<String, Object> responseData = new HashMap<>();

            switch (provider.toLowerCase()) {
                case "google":
                    url = "https://www.googleapis.com/oauth2/v3/tokeninfo?id_token=" + token;
                    break;
                case "microsoft":
                    url = "https://login.microsoftonline.com/common/oauth2/v2.0/token";
                    headers.setContentType(MediaType.APPLICATION_X_WWW_FORM_URLENCODED);
                    String requestBody = "client_id=" + microsoftClientId +
                            "&client_secret=" + microsoftClientSecret +
                            "&grant_type=authorization_code" +
                            "&redirect_uri=" + "http://localhost:8080/api/auth/oauth2/microsoft" +
                            "&code=" + token;
                    HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
                    ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);
                    if (response.getStatusCode() == HttpStatus.OK) {
                        responseData = response.getBody();
                    } else {
                        return new IntegrationResponse(false, "Microsoft SSO authentication failed", responseData, response.getStatusCode().toString());
                    }
                    break;
                default:
                    return new IntegrationResponse(false, "Unsupported SSO provider: " + provider, null, null);
            }

            if (provider.equalsIgnoreCase("google")) {
                ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
                if (response.getStatusCode() == HttpStatus.OK) {
                    responseData = response.getBody();
                } else {
                    return new IntegrationResponse(false, "Google SSO authentication failed", responseData, response.getStatusCode().toString());
                }
            }

            String email = (String) responseData.get("email");
            if (email == null) {
                email = (String) responseData.get("upn"); // Pour Microsoft
            }

            User user = userRepository.findByEmail(email)
                    .orElseGet(() -> {
                        User newUser = new User();
                        newUser.setEmail(email);
                        newUser.setUsername(email.split("@")[0]);
                        newUser.setPassword("SSO_USER_" + UUID.randomUUID().toString().substring(0, 8));
                        newUser.setIsActive(true);
                        return userRepository.save(newUser);
                    });

            Map<String, Object> result = new HashMap<>();
            result.put("userId", user.getId());
            result.put("username", user.getUsername());
            result.put("email", user.getEmail());
            result.put("provider", provider);

            return new IntegrationResponse(true, "SSO authentication successful", result, null);
        } catch (Exception e) {
            return new IntegrationResponse(false, "Error during SSO authentication: " + e.getMessage(), null, e.getClass().getSimpleName());
        }
    }

    public IntegrationResponse getERPEmployeeData(String employeeId) {
        if (!erpEnabled) {
            return new IntegrationResponse(false, "ERP integration is not enabled", null, null);
        }

        try {
            String url = erpBaseUrl + "/api/employees/" + employeeId;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + erpApiKey);

            HttpEntity<String> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return new IntegrationResponse(true, "ERP employee data retrieved successfully", response.getBody(), null);
            } else {
                return new IntegrationResponse(false, "Failed to retrieve ERP employee data", response.getBody(), response.getStatusCode().toString());
            }
        } catch (Exception e) {
            return new IntegrationResponse(false, "Error retrieving ERP employee data: " + e.getMessage(), null, e.getClass().getSimpleName());
        }
    }
}