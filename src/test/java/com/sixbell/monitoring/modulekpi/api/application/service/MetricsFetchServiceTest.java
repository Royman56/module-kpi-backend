package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MetricsFetchServiceTest {

    private MetricsFetchService metricsFetchService;

    @Mock
    private ExternalApiPort externalApiPort;

    @Mock
    private MetricsConfigRepository configRepository;

    private MetricsConfig testConfig1;
    private MetricsConfig testConfig2;
    private Kpi testKpi1;
    private Kpi testKpi2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        metricsFetchService = new MetricsFetchService(externalApiPort, configRepository);

        // Create test configs
        testConfig1 = new MetricsConfig();
        testConfig1.setSiteId("test-site-1");
        testConfig1.setDateRange("1h");

        testConfig2 = new MetricsConfig();
        testConfig2.setSiteId("test-site-2");
        testConfig2.setDateRange("24h");

        // Create test KPIs
        testKpi1 = new Kpi();
        testKpi1.setName("Test KPI 1");
        testKpi1.setStatus(true);
        testKpi1.setMetrics(new java.util.ArrayList<>(List.of("pageviews", "visitors")));
        testKpi1.setConfig(testConfig1);

        testKpi2 = new Kpi();
        testKpi2.setName("Test KPI 2");
        testKpi2.setStatus(true);
        testKpi2.setMetrics(new java.util.ArrayList<>(List.of("bounce_rate")));
        testKpi2.setConfig(testConfig2);

        // Mock repository behavior
        when(configRepository.findAllConfigsWithActiveKpis()).thenReturn(List.of(testConfig1, testConfig2));
        when(configRepository.findActiveMetricsByConfigId(testConfig1.getId())).thenReturn(List.of("pageviews", "visitors"));
        when(configRepository.findActiveMetricsByConfigId(testConfig2.getId())).thenReturn(List.of("bounce_rate"));
        when(configRepository.findDimensionsByConfigId(testConfig1.getId())).thenReturn(List.of("visit:device"));
        when(configRepository.findDimensionsByConfigId(testConfig2.getId())).thenReturn(List.of("visit:device"));
    }

    @Test
    void testFetchAllMetricsAsync_WithMultipleConfigs() throws ExecutionException, InterruptedException {
        // Arrange
        ExternalApiResponse response1 = createMockResponse();
        ExternalApiResponse response2 = createMockResponse();

        when(externalApiPort.fetchExternalData(any(ExternalApiRequest.class)))
                .thenReturn(response1)
                .thenReturn(response2);

        // Act
        CompletableFuture<List<ExternalApiResponse>> future = metricsFetchService.fetchAllMetricsAsync();
        List<ExternalApiResponse> results = future.get();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());

        // Verify external API calls
        verify(externalApiPort, times(2)).fetchExternalData(any(ExternalApiRequest.class));
    }

    @Test
    void testFetchAllMetricsAsync_WithSingleConfig() throws ExecutionException, InterruptedException {
        // Arrange - Mock only one config
        when(configRepository.findAllConfigsWithActiveKpis()).thenReturn(List.of(testConfig1));

        ExternalApiResponse response = createMockResponse();
        when(externalApiPort.fetchExternalData(any(ExternalApiRequest.class)))
                .thenReturn(response);

        // Act
        CompletableFuture<List<ExternalApiResponse>> future = metricsFetchService.fetchAllMetricsAsync();
        List<ExternalApiResponse> results = future.get();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());

        verify(externalApiPort, times(1)).fetchExternalData(any(ExternalApiRequest.class));
    }

    @Test
    void testFetchAllMetricsAsync_WithNoActiveKPIs() throws ExecutionException, InterruptedException {
        // Arrange - Mock no active configs
        when(configRepository.findAllConfigsWithActiveKpis()).thenReturn(List.of());

        // Act
        CompletableFuture<List<ExternalApiResponse>> future = metricsFetchService.fetchAllMetricsAsync();
        List<ExternalApiResponse> results = future.get();

        // Assert
        assertNotNull(results);
        assertEquals(0, results.size());

        verify(externalApiPort, never()).fetchExternalData(any(ExternalApiRequest.class));
    }

    @Test
    void testFetchAllMetricsAsync_WithExternalApiException() {
        // Arrange
        when(externalApiPort.fetchExternalData(any(ExternalApiRequest.class)))
                .thenThrow(new RuntimeException("External API error"));

        // Act & Assert
        CompletableFuture<List<ExternalApiResponse>> future = metricsFetchService.fetchAllMetricsAsync();
        
        assertThrows(ExecutionException.class, future::get);
        verify(externalApiPort, times(2)).fetchExternalData(any(ExternalApiRequest.class));
    }

    private ExternalApiResponse createMockResponse() {
        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews", "visitors"));
        query.setDimensions(List.of("visit:device"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of("2023-01-01 00:00:00", "desktop"));
        result.setMetrics(List.of(100, 50));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        return response;
    }
} 