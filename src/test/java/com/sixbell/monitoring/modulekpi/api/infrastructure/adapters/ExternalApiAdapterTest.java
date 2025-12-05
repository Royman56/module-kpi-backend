package com.sixbell.monitoring.modulekpi.api.infrastructure.adapters;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaQueryRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.GrafanaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalApiAdapterTest {
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExternalApiAdapter adapter;

    @BeforeEach
    void setUp() {
        // Set required fields via reflection (since @Value is not used in test context)
        setField("externalApiUrl", "http://mock-api");
        setField("token", "mock-token");
        setField("grafanaApiUrl", "http://mock-grafana");
        setField("grafanaApiToken", "mock-grafana-token");
        setField("grafanaDatasourceUid", "mock-ds-uid");
    }

    private void setField(String field, String value) {
        try {
            var f = ExternalApiAdapter.class.getDeclaredField(field);
            f.setAccessible(true);
            f.set(adapter, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void fetchExternalData_shouldReturnResponseOnSuccess() {
        ExternalApiRequest request = new ExternalApiRequest();
        ExternalApiResponse expectedResponse = new ExternalApiResponse();
        ResponseEntity<ExternalApiResponse> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(ExternalApiResponse.class)))
                .thenReturn(responseEntity);

        ExternalApiResponse result = adapter.fetchExternalData(request);
        assertSame(expectedResponse, result);
    }

    @Test
    void fetchExternalData_shouldThrowOnHttpClientError() {
        ExternalApiRequest request = new ExternalApiRequest();
        HttpClientErrorException ex = HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", HttpHeaders.EMPTY, new byte[0], null);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(ExternalApiResponse.class)))
                .thenThrow(ex);
        assertThrows(HttpClientErrorException.class, () -> adapter.fetchExternalData(request));
    }

    @Test
    void fetchExternalData_shouldSetCorrectHeaders() {
        ExternalApiRequest request = new ExternalApiRequest();
        ExternalApiResponse expectedResponse = new ExternalApiResponse();
        ResponseEntity<ExternalApiResponse> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);
        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), captor.capture(), eq(ExternalApiResponse.class)))
                .thenReturn(responseEntity);
        adapter.fetchExternalData(request);
        HttpEntity<?> entity = captor.getValue();
        HttpHeaders headers = entity.getHeaders();
        assertEquals(MediaType.APPLICATION_JSON, headers.getContentType());
        assertEquals("Bearer mock-token", headers.getFirst("Authorization"));
    }

    @Test
    void fetchMetrics_shouldReturnResponseOnSuccess() {
        GrafanaResponse expected = new GrafanaResponse();
        ResponseEntity<GrafanaResponse> responseEntity = new ResponseEntity<>(expected, HttpStatus.OK);
        when(restTemplate.exchange(contains("/api/ds/query"), eq(HttpMethod.POST), any(HttpEntity.class), eq(GrafanaResponse.class)))
                .thenReturn(responseEntity);
        GrafanaResponse result = adapter.fetchMetrics("metric1");
        assertSame(expected, result);
    }

    @Test
    void fetchMetrics_shouldSetCorrectHeadersAndBody() {
        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);
        ResponseEntity<GrafanaResponse> responseEntity = new ResponseEntity<>(new GrafanaResponse(), HttpStatus.OK);
        when(restTemplate.exchange(contains("/api/ds/query"), eq(HttpMethod.POST), captor.capture(), eq(GrafanaResponse.class)))
                .thenReturn(responseEntity);
        adapter.fetchMetrics("metric2");
        HttpEntity<?> entity = captor.getValue();
        HttpHeaders headers = entity.getHeaders();
        assertEquals(MediaType.APPLICATION_JSON, headers.getContentType());
        assertEquals("Bearer mock-grafana-token", headers.getFirst(HttpHeaders.AUTHORIZATION));
        assertTrue(entity.getBody() instanceof GrafanaQueryRequest);
        GrafanaQueryRequest body = (GrafanaQueryRequest) entity.getBody();
        assertNotNull(body.getQueries());
        assertEquals(1, body.getQueries().size());
        assertTrue(body.getQueries().get(0).getExpr().contains("metric2"));
    }
} 