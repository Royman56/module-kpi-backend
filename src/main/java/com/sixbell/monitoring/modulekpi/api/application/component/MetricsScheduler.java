package com.sixbell.monitoring.modulekpi.api.application.component;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.application.service.MetricsFetchService;
import com.sixbell.monitoring.modulekpi.api.application.service.MetricsProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MetricsScheduler {

    private final ThreadPoolTaskScheduler taskScheduler;
    private final MetricsFetchService metricsFetchService;
    private final MetricsProcessorService metricsProcessorService;

    @Scheduled(cron = "${scheduler.cronExpression}")
    public void fetchAndSendMetrics() {
        log.info("Iniciando tarea programada para obtener y enviar métricas.");
        taskScheduler.execute(this::fetchMetricsWithRetry);
    }

    @Retryable(
            retryFor = {RuntimeException.class},
            maxAttemptsExpression = "${scheduler.maxAttempts}",
            backoff = @Backoff(delayExpression = "${scheduler.retryDelay}")
    )
    public void fetchMetricsWithRetry() {
        log.info("Iniciando proceso de fetch de métricas...");

        metricsFetchService.fetchAllMetricsAsync().thenAccept(metricsData -> {
            for (ExternalApiResponse data : metricsData) {
                metricsProcessorService.processMetrics(data);
            }

            log.info("Métricas enviadas a OpenTelemetry.");
        }).exceptionally(ex -> {
            log.error("Error en fetch de métricas", ex);
            return null;
        });
    }

    @Recover
    public void recover(Exception e) {
        log.error("Error final tras agotar reintentos: {}", e.getMessage(), e);
    }
}