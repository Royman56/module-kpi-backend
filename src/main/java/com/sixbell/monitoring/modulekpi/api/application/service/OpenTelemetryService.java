package com.sixbell.monitoring.modulekpi.api.application.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenTelemetryService {

    private final MeterRegistry meterRegistry;

    public void sendMetric(String metricName, double value) {
        log.info("Enviando métrica a Prometheus: {} = {}", metricName, value);
        meterRegistry.gauge(metricName, value);
    }

    public void sendMetric(String metricName, String deviceType) {
        log.info("Enviando métrica a Prometheus: Device={}", deviceType);
        meterRegistry.gauge(metricName, Tags.of("device", deviceType), 1);
    }

    public void sendMetric(String metricName, double value, String pageView) {
        log.info("Enviando métrica a Prometheus: {} = {}, metric={}", metricName, value, pageView);
        meterRegistry.gauge(metricName, Tags.of("metric", pageView), value);
    }
}
