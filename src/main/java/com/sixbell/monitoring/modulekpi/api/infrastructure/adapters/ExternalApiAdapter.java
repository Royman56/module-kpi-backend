package com.sixbell.monitoring.modulekpi.api.infrastructure.adapters;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaQueryRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalApiAdapter implements ExternalApiPort {

    private final RestTemplate restTemplate;

    @Value("${api.external.url}")
    private String externalApiUrl;

    @Value("${api.external.token}")
    private String token;

    @Value("${api.external.grafanaUrl}")
    private String grafanaApiUrl;

    @Value("${api.external.grafanaToken}")
    private String grafanaApiToken;

    @Value("${api.external.grafanaDatasource}")
    private String grafanaDatasourceUid;

    @Override
    public ExternalApiResponse fetchExternalData(ExternalApiRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);

        HttpEntity<ExternalApiRequest> entity = new HttpEntity<>(request, headers);

        log.info("=== Request Details ===");
        log.info("URL: {}", externalApiUrl);
        log.info("Headers: {}", headers);
        log.info("Request Body: {}", request);
        log.info("====================");

        try {
            ResponseEntity<ExternalApiResponse> response = restTemplate.exchange(
                    externalApiUrl,
                    HttpMethod.POST,
                    entity,
                    ExternalApiResponse.class
            );

            log.info("Respuesta obtenida de Plausible: {}", response);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("Error en la petición HTTP: {}", e.getResponseBodyAsString());
            log.error("Status code: {}", e.getStatusCode());
            log.error("Headers de respuesta: {}", e.getResponseHeaders());
            throw e;
        }
    }

    @Override
    public GrafanaResponse fetchMetrics(String metricName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(grafanaApiToken);

        GrafanaQueryRequest requestBody = buildRequestBody(metricName);
        HttpEntity<GrafanaQueryRequest> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<GrafanaResponse> response = restTemplate.exchange(
                grafanaApiUrl + "/api/ds/query",
                HttpMethod.POST,
                entity,
                GrafanaResponse.class
        );

        log.info("Respuesta obtenida de Grafana para {}: {}", metricName, response);
        return response.getBody();
    }

    private GrafanaQueryRequest buildRequestBody(String metricName) {
        return new GrafanaQueryRequest(
                List.of(new GrafanaQueryRequest.Query(
                        "A",
                        new GrafanaQueryRequest.Datasource(grafanaDatasourceUid),
                        metricName + " offset -1h",
                        "time_series",
                        60000,
                        1000
                )),
                "now-24h",
                "now"
        );
    }
}
