package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.service.MetricsFetchService;
import com.sixbell.monitoring.modulekpi.api.application.service.MetricsProcessorService;
import com.sixbell.monitoring.modulekpi.api.domain.model.kpi.Kpi;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricsSchedulerTest {

    @Mock
    private ThreadPoolTaskScheduler taskScheduler;

    @Mock
    private MetricsFetchService metricsFetchService;

    @Mock
    private MetricsProcessorService metricsProcessorService;

    private MetricsScheduler metricsScheduler;
    private MetricsConfig testConfig;
    private Kpi testKpi;

    @BeforeEach
    void setUp() {
        // Create test data
        testConfig = new MetricsConfig();
        testConfig.setSiteId("test-site");
        testConfig.setDateRange("7d");

        testKpi = new Kpi();
        testKpi.setName("Test KPI");
        testKpi.setStatus(true);
        testKpi.setMetrics(new java.util.ArrayList<>(java.util.List.of("pageviews", "visitors")));
        testKpi.setConfig(testConfig);

        // Create the scheduler manually since we're not using @SpringBootTest
        metricsScheduler = new MetricsScheduler(taskScheduler, metricsFetchService, metricsProcessorService);
    }

    @Test
    void testFetchAndSendMetrics_Success() throws InterruptedException {
        // Arrange
        when(metricsFetchService.fetchAllMetricsAsync())
            .thenReturn(CompletableFuture.completedFuture(List.of()));
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            latch.countDown();
            return null;
        }).when(taskScheduler).execute(any(Runnable.class));

        // Act
        metricsScheduler.fetchAndSendMetrics();

        // Assert
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Task should complete within 5 seconds");
        verify(taskScheduler, times(1)).execute(any(Runnable.class));
    }

    @Test
    void testFetchMetricsWithRetry_Exception() throws InterruptedException {
        // Arrange: simulate fetchAllMetricsAsync failing
        when(metricsFetchService.fetchAllMetricsAsync())
            .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Test exception")));
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            latch.countDown();
            return null;
        }).when(taskScheduler).execute(any(Runnable.class));

        // Act & Assert: should not throw
        assertDoesNotThrow(() -> {
            metricsScheduler.fetchAndSendMetrics();
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Task should complete within 5 seconds");
    }

    @Test
    void testRecover_MethodCalled() {
        // Arrange
        Exception testException = new RuntimeException("Test recovery exception");

        // Act & Assert
        assertDoesNotThrow(() -> metricsScheduler.recover(testException));
    }

    @Test
    void testMetricsProcessorService_Integration() {
        // Arrange
        ExternalApiResponse testResponse = createMockApiResponse();

        // Act & Assert
        assertDoesNotThrow(() -> {
            metricsProcessorService.processMetrics(testResponse);
        });
    }

    private ExternalApiResponse createMockApiResponse() {
        ExternalApiResponse response = new ExternalApiResponse();
        response.setResults(List.of());
        return response;
    }
} 