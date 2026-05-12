package com.todayholding.sirh.service;

import com.todayholding.sirh.dto.request.ExternalApiRequest;
import com.todayholding.sirh.model.ExternalApiLog;
import com.todayholding.sirh.repository.ExternalApiLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ExternalApiLogRepository externalApiLogRepository;

    @Value("${external-api.erp.base-url:}")
    private String erpBaseUrl;

    @Value("${external-api.bank.base-url:}")
    private String bankBaseUrl;

    @Value("${external-api.sso.base-url:}")
    private String ssoBaseUrl;

    /**
     * Effectue un appel à une API externe (générique).
     */
    public Map<String, Object> callExternalApi(ExternalApiRequest request) {
        String baseUrl = getBaseUrl(request.getApiName());
        String url = baseUrl + request.getEndpoint();

        // Construire l'URI avec les paramètres de requête
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(url);
        if (request.getQueryParams() != null) {
            request.getQueryParams().forEach(uriBuilder::queryParam);
        }
        URI uri = uriBuilder.build().toUri();

        // Construire les en-têtes
        HttpHeaders headers = new HttpHeaders();
        if (request.getHeaders() != null) {
            request.getHeaders().forEach(headers::set);
        }
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Construire la requête
        HttpEntity<?> httpEntity;
        if (request.getData() != null) {
            httpEntity = new HttpEntity<>(request.getData(), headers);
        } else {
            httpEntity = new HttpEntity<>(headers);
        }

        // Effectuer l'appel
        ResponseEntity<Map> response = null;
        ExternalApiLog log = ExternalApiLog.builder()
                .apiName(request.getApiName())
                .endpoint(request.getEndpoint())
                .method(request.getMethod())
                .requestData(request.getData() != null ? request.getData().toString() : null)
                .requestTime(LocalDateTime.now())
                .status("PENDING")
                .build();

        try {
            response = restTemplate.exchange(
                    uri,
                    HttpMethod.valueOf(request.getMethod()),
                    httpEntity,
                    Map.class
            );

            log.setStatus("SUCCESS");
            log.setResponseStatus(response.getStatusCodeValue());
            log.setResponseData(response.getBody() != null ? response.getBody().toString() : null);
            log.setResponseTime(LocalDateTime.now());

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.setStatus("FAILED");
            log.setResponseStatus(e.getStatusCode().value());
            log.setResponseData(e.getResponseBodyAsString());
            log.setResponseTime(LocalDateTime.now());
            throw new RuntimeException("Erreur lors de l'appel à l'API " + request.getApiName() + ": " + e.getMessage(), e);
        } catch (Exception e) {
            log.setStatus("ERROR");
            log.setResponseData(e.getMessage());
            log.setResponseTime(LocalDateTime.now());
            throw new RuntimeException("Erreur lors de l'appel à l'API " + request.getApiName() + ": " + e.getMessage(), e);
        } finally {
            externalApiLogRepository.save(log);
        }

        // Retourner la réponse
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("status", response.getStatusCodeValue());
        result.put("data", response.getBody());
        result.put("timestamp", LocalDateTime.now());

        return result;
    }

    /**
     * Effectue un appel à l'API ERP.
     */
    public Map<String, Object> callErpApi(ExternalApiRequest request) {
        request.setApiName("ERP");
        return callExternalApi(request);
    }

    /**
     * Effectue un appel à l'API bancaire.
     */
    public Map<String, Object> callBankApi(ExternalApiRequest request) {
        request.setApiName("BANK");
        return callExternalApi(request);
    }

    /**
     * Synchronise les employés avec l'ERP.
     */
    @Transactional
    public Map<String, Object> syncEmployeesWithErp(boolean fullSync) {
        ExternalApiRequest request = new ExternalApiRequest();
        request.setApiName("ERP");
        request.setEndpoint("/api/employees/sync");
        request.setMethod("POST");
        request.setData(Map.of("fullSync", fullSync));

        Map<String, Object> response = callErpApi(request);

        // Traiter la réponse (ex: mettre à jour les employés locaux)
        if ((boolean) response.get("success")) {
            // Logique de synchronisation
        }

        return response;
    }

    /**
     * Synchronise les paies avec l'ERP.
     */
    @Transactional
    public Map<String, Object> syncPayrollsWithErp(String month) {
        ExternalApiRequest request = new ExternalApiRequest();
        request.setApiName("ERP");
        request.setEndpoint("/api/payrolls/sync");
        request.setMethod("POST");
        request.setData(Map.of("month", month));

        Map<String, Object> response = callErpApi(request);

        // Traiter la réponse
        if ((boolean) response.get("success")) {
            // Logique de synchronisation
        }

        return response;
    }

    /**
     * Synchronise les congés avec l'ERP.
     */
    @Transactional
    public Map<String, Object> syncLeavesWithErp(String startDate, String endDate) {
        ExternalApiRequest request = new ExternalApiRequest();
        request.setApiName("ERP");
        request.setEndpoint("/api/leaves/sync");
        request.setMethod("POST");
        request.setData(Map.of(
                "startDate", startDate,
                "endDate", endDate
        ));

        Map<String, Object> response = callErpApi(request);

        // Traiter la réponse
        if ((boolean) response.get("success")) {
            // Logique de synchronisation
        }

        return response;
    }

    /**
     * Vérifie la connectivité avec une API externe.
     */
    public Map<String, Object> checkExternalApiConnectivity(String apiName) {
        ExternalApiRequest request = new ExternalApiRequest();
        request.setApiName(apiName);
        request.setEndpoint("/api/health");
        request.setMethod("GET");

        try {
            Map<String, Object> response = callExternalApi(request);
            return Map.of(
                    "success", true,
                    "apiName", apiName,
                    "status", response.get("status"),
                    "timestamp", LocalDateTime.now()
            );
        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "apiName", apiName,
                    "error", e.getMessage(),
                    "timestamp", LocalDateTime.now()
            );
        }
    }

    /**
     * Récupère les logs des appels aux API externes.
     */
    public List<Map<String, Object>> getExternalApiLogs(String apiName, String status, int page, int size) {
        return externalApiLogRepository.findByApiNameAndStatus(apiName, status, org.springframework.data.domain.PageRequest.of(page, size))
                .stream()
                .map(log -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", log.getId());
                    map.put("apiName", log.getApiName());
                    map.put("endpoint", log.getEndpoint());
                    map.put("method", log.getMethod());
                    map.put("status", log.getStatus());
                    map.put("requestTime", log.getRequestTime());
                    map.put("responseTime", log.getResponseTime());
                    map.put("responseStatus", log.getResponseStatus());
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère les statistiques des appels aux API externes.
     */
    public Map<String, Object> getExternalApiStats(String apiName, String period) {
        Map<String, Object> stats = new HashMap<>();

        // Statistiques globales
        long totalCalls = externalApiLogRepository.count();
        long successCalls = externalApiLogRepository.countByStatus("SUCCESS");
        long failedCalls = externalApiLogRepository.countByStatus("FAILED");
        long errorCalls = externalApiLogRepository.countByStatus("ERROR");

        stats.put("totalCalls", totalCalls);
        stats.put("successCalls", successCalls);
        stats.put("failedCalls", failedCalls);
        stats.put("errorCalls", errorCalls);
        stats.put("successRate", totalCalls > 0 ? (double) successCalls / totalCalls * 100 : 0);

        // Statistiques par API
        if (apiName != null) {
            Map<String, Object> apiStats = new HashMap<>();
            long apiTotalCalls = externalApiLogRepository.countByApiName(apiName);
            long apiSuccessCalls = externalApiLogRepository.countByApiNameAndStatus(apiName, "SUCCESS");
            apiStats.put("totalCalls", apiTotalCalls);
            apiStats.put("successCalls", apiSuccessCalls);
            apiStats.put("successRate", apiTotalCalls > 0 ? (double) apiSuccessCalls / apiTotalCalls * 100 : 0);
            stats.put(apiName, apiStats);
        } else {
            // Statistiques pour toutes les APIs
            Map<String, Object> allApiStats = new HashMap<>();
            externalApiLogRepository.findAllApiNames().forEach(name -> {
                long total = externalApiLogRepository.countByApiName(name);
                long success = externalApiLogRepository.countByApiNameAndStatus(name, "SUCCESS");
                allApiStats.put(name, Map.of(
                        "totalCalls", total,
                        "successCalls", success,
                        "successRate", total > 0 ? (double) success / total * 100 : 0
                ));
            });
            stats.put("byApi", allApiStats);
        }

        return stats;
    }

    /**
     * Récupère l'URL de base pour une API externe.
     */
    private String getBaseUrl(String apiName) {
        switch (apiName.toUpperCase()) {
            case "ERP":
                return erpBaseUrl;
            case "BANK":
                return bankBaseUrl;
            case "SSO":
                return ssoBaseUrl;
            default:
                throw new RuntimeException("API externe non configurée: " + apiName);
        }
    }
}
