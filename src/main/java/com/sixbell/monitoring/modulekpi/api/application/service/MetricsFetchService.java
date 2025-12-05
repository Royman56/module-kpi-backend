package com.sixbell.monitoring.modulekpi.api.application.service;

import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiRequest;
import com.sixbell.monitoring.modulekpi.api.application.commons.ExternalApiResponse;
import com.sixbell.monitoring.modulekpi.api.domain.model.metricsconfig.MetricsConfig;
import com.sixbell.monitoring.modulekpi.api.domain.port.ExternalApiPort;
import com.sixbell.monitoring.modulekpi.api.infrastructure.repository.MetricsConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricsFetchService {

    private final ExternalApiPort externalApiPort;
    private final MetricsConfigRepository configRepository;

    public CompletableFuture<List<ExternalApiResponse>> fetchAllMetricsAsync() {
        List<MetricsConfig> configs = configRepository.findAllConfigsWithActiveKpis();

        List<CompletableFuture<ExternalApiResponse>> futures = configs.stream()
                .map(config -> {
                    List<String> metrics = configRepository.findActiveMetricsByConfigId(config.getId());
                    List<String> dimensions = configRepository.findDimensionsByConfigId(config.getId());

                    ExternalApiRequest request = new ExternalApiRequest(
                            config.getSiteId(), metrics, config.getDateRange(), dimensions);

                    return CompletableFuture.supplyAsync(() -> externalApiPort.fetchExternalData(request));
                })
                .toList();

        // Unir todas las respuestas en una lista cuando terminen todas las llamadas
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

}
