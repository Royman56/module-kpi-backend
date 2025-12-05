package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MetricsProcessorServiceTest {

    private MetricsProcessorService metricsProcessorService;

    @Mock
    private OpenTelemetryService openTelemetryService;

    @Mock
    private MetricsConfigRepository configRepository;

    private MetricsConfig testConfig;
    private Kpi testKpi;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        metricsProcessorService = new MetricsProcessorService(openTelemetryService, configRepository);

        // Create test config
        testConfig = new MetricsConfig();
        testConfig.setSiteId("test-site");
        testConfig.setDateRange("1h");

        // Create test KPI
        testKpi = new Kpi();
        testKpi.setName("Test KPI");
        testKpi.setStatus(true);
        testKpi.setMetrics(new java.util.ArrayList<>(List.of("pageviews", "visitors")));
        testKpi.setConfig(testConfig);

        // Mock repository behavior
        when(configRepository.findActiveKpis()).thenReturn(List.of(testKpi));
    }

    @Test
    void testProcessMetrics_WithValidData() {
        // Arrange
        String targetTimestamp = LocalDateTime.now().minusHours(1).truncatedTo(java.time.temporal.ChronoUnit.HOURS)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00:00"));

        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews", "visitors"));
        query.setDimensions(List.of("visit:device"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of(targetTimestamp, "desktop"));
        result.setMetrics(List.of(100, 50));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert - Only one call is made for device type
        verify(openTelemetryService, times(1)).sendMetric(anyString(), any());
        verify(openTelemetryService).sendMetric("Device_type", targetTimestamp);
    }

    @Test
    void testProcessMetrics_WithNoResults() {
        // Arrange
        ExternalApiResponse response = new ExternalApiResponse();
        response.setResults(List.of());

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }

    @Test
    void testProcessMetrics_WithNullResults() {
        // Arrange
        ExternalApiResponse response = new ExternalApiResponse();
        response.setResults(null);

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }

    @Test
    void testProcessMetrics_WithNoMatchingTimestamp() {
        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews"));
        query.setDimensions(List.of("visit:device"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of("2023-01-01 00:00:00")); // Different timestamp
        result.setMetrics(List.of(100));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }

    @Test
    void testProcessMetrics_DurationOfStayPerView() {
        // Arrange
        String targetTimestamp = LocalDateTime.now().minusHours(1).truncatedTo(java.time.temporal.ChronoUnit.HOURS)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00:00"));

        Kpi durationKpi = new Kpi();
        durationKpi.setName("Duration of stay per view");
        durationKpi.setStatus(true);
        durationKpi.setMetrics(new java.util.ArrayList<>(List.of("visit_duration")));
        durationKpi.setConfig(testConfig);

        when(configRepository.findActiveKpis()).thenReturn(List.of(durationKpi));

        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("visit_duration"));
        query.setDimensions(List.of("visit:page"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of(targetTimestamp, "/homepage"));
        result.setMetrics(List.of(300)); // 5 minutes

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert - Use the actual metric name from the service
        verify(openTelemetryService).sendMetric("Duration of stay per view", 300.0, "/homepage");
    }

    @Test
    void testProcessMetrics_ConversionRate() {
        // Arrange
        Kpi conversionKpi = new Kpi();
        conversionKpi.setName("Conversion rate");
        conversionKpi.setStatus(true);
        conversionKpi.setMetrics(new java.util.ArrayList<>(List.of("conversion_rate")));
        conversionKpi.setConfig(testConfig);

        when(configRepository.findActiveKpis()).thenReturn(List.of(conversionKpi));

        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("conversion_rate"));
        query.setDimensions(List.of("visit:goal"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of("signup", "2023-01-01 00:00:00"));
        result.setMetrics(List.of(25)); // 25% conversion rate

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert - Use the actual metric name from the service
        verify(openTelemetryService).sendMetric("Conversion rate", 25.0, "signup");
    }

    @Test
    void testProcessMetrics_WithMultipleKPIs() {
        // Arrange
        Kpi secondKpi = new Kpi();
        secondKpi.setName("Second KPI");
        secondKpi.setStatus(true);
        secondKpi.setMetrics(new java.util.ArrayList<>(List.of("bounce_rate")));
        secondKpi.setConfig(testConfig);

        when(configRepository.findActiveKpis()).thenReturn(List.of(testKpi, secondKpi));

        String targetTimestamp = LocalDateTime.now().minusHours(1).truncatedTo(java.time.temporal.ChronoUnit.HOURS)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00:00"));

        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews", "visitors", "bounce_rate"));
        query.setDimensions(List.of("visit:device"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of(targetTimestamp));
        result.setMetrics(List.of(100, 50, 30));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert - Only one call is made for device type
        verify(openTelemetryService, times(1)).sendMetric(anyString(), any());
        verify(openTelemetryService).sendMetric("Device_type", targetTimestamp);
    }

    @Test
    void testProcessMetrics_WithInactiveKPIs() {
        // Arrange
        testKpi.setStatus(false);
        when(configRepository.findActiveKpis()).thenReturn(List.of());

        String targetTimestamp = LocalDateTime.now().minusHours(1).truncatedTo(java.time.temporal.ChronoUnit.HOURS)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00:00"));

        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews"));
        query.setDimensions(List.of("visit:device"));

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of(targetTimestamp));
        result.setMetrics(List.of(100));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }

    @Test
    void testProcessMetrics_WithEmptyDimensions() {
        // Arrange
        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews"));
        query.setDimensions(List.of());

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(List.of());
        result.setMetrics(List.of(100));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act
        metricsProcessorService.processMetrics(response);

        // Assert
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }

    @Test
    void testProcessMetrics_WithNullDimensions() {
        // Arrange
        ExternalApiResponse.Query query = new ExternalApiResponse.Query();
        query.setMetrics(List.of("pageviews"));
        query.setDimensions(null);

        ExternalApiResponse.Result result = new ExternalApiResponse.Result();
        result.setDimensions(null);
        result.setMetrics(List.of(100));

        ExternalApiResponse response = new ExternalApiResponse();
        response.setQuery(query);
        response.setResults(List.of(result));

        // Act & Assert - This should throw NullPointerException due to null dimensions
        assertThrows(NullPointerException.class, () -> metricsProcessorService.processMetrics(response));
        verify(openTelemetryService, never()).sendMetric(anyString(), anyDouble());
    }
} 